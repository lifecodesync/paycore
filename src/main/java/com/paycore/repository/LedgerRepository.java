package com.paycore.repository;

import com.paycore.domain.TransferResult;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;

public class LedgerRepository {
    private final String url;
    private final String user;
    private final String password;

    public LedgerRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public long getBalancePaise(long accountId) throws SQLException {
        String sql = "SELECT balance_paise FROM accounts WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Account not found: " + accountId);
                }
                return rs.getLong("balance_paise");
            }
        }
    }

    public boolean recordWebhook(String eventId, long paymentId) throws SQLException {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Event ID cannot be blank");
        }
        String sql = "INSERT INTO processed_events (event_id, payment_id) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eventId);
            ps.setLong(2, paymentId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                return false;
            }
            throw e;
        }
    }

    public TransferResult transfer(String idempotencyKey, long fromId, long toId,
                                   long amountPaise, String currency) throws SQLException {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key cannot be blank");
        }
        if (fromId == toId) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (amountPaise <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (!"INR".equals(currency) && !"USD".equals(currency)) {
            throw new IllegalArgumentException("Currency must be INR or USD");
        }

        String fp = fingerprint(fromId, toId, amountPaise, currency);
        long firstId = Math.min(fromId, toId);
        long secondId = Math.max(fromId, toId);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);
            try {
                lockAccount(conn, firstId);
                lockAccount(conn, secondId);

                long paymentId;
                String insertPayment =
                        "INSERT INTO payments (idempotency_key, from_account_id, to_account_id, amount_paise, currency, status, request_fingerprint) "
                        + "VALUES (?, ?, ?, ?, ?, 'CAPTURED', ?) RETURNING id";
                try (PreparedStatement ps = conn.prepareStatement(insertPayment)) {
                    ps.setString(1, idempotencyKey);
                    ps.setLong(2, fromId);
                    ps.setLong(3, toId);
                    ps.setLong(4, amountPaise);
                    ps.setString(5, currency);
                    ps.setString(6, fp);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        paymentId = rs.getLong("id");
                    }
                } catch (SQLException e) {
                    if ("23505".equals(e.getSQLState())) {
                        conn.rollback();
                        String savedFp = lookupFingerprint(idempotencyKey);
                        return fp.equals(savedFp) ? TransferResult.REPLAYED : TransferResult.CONFLICT;
                    }
                    throw e;
                }

                updateBalance(conn, fromId, -amountPaise);
                updateBalance(conn, toId, amountPaise);
                insertLedgerEntry(conn, paymentId, fromId, "DEBIT", amountPaise);
                insertLedgerEntry(conn, paymentId, toId, "CREDIT", amountPaise);

                conn.commit();
                return TransferResult.PROCESSED;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void lockAccount(Connection conn, long accountId) throws SQLException {
        String sql = "SELECT id FROM accounts WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Account not found: " + accountId);
                }
            }
        }
    }

    private void updateBalance(Connection conn, long accountId, long deltaPaise) throws SQLException {
        String sql = "UPDATE accounts SET balance_paise = balance_paise + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, deltaPaise);
            ps.setLong(2, accountId);
            ps.executeUpdate();
        }
    }

    private void insertLedgerEntry(Connection conn, long paymentId, long accountId,
                                   String entryType, long amountPaise) throws SQLException {
        String sql = "INSERT INTO ledger_entries (payment_id, account_id, entry_type, amount_paise) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, paymentId);
            ps.setLong(2, accountId);
            ps.setString(3, entryType);
            ps.setLong(4, amountPaise);
            ps.executeUpdate();
        }
    }

    private String fingerprint(long fromId, long toId, long amountPaise, String currency) {
        String canonical = "TRANSFER|" + fromId + "|" + toId + "|" + amountPaise + "|" + currency;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(canonical.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private String lookupFingerprint(String idempotencyKey) throws SQLException {
        String sql = "SELECT request_fingerprint FROM payments WHERE idempotency_key = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idempotencyKey);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Missing payment for duplicate key: " + idempotencyKey);
                }
                return rs.getString("request_fingerprint");
            }
        }
    }
}