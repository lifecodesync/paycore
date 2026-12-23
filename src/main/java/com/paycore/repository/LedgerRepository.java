package com.paycore.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
    public boolean transfer(String idempotencyKey, long fromId, long toId, long amountPaise, String currency)
            throws SQLException {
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

        long firstId = Math.min(fromId, toId);
        long secondId = Math.max(fromId, toId);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false); // BEGIN;
            try {
                // 1. Lock both rows in deterministic order (deadlock-free across all servers)
                lockAccount(conn, firstId);
                lockAccount(conn, secondId);

                // 2. Insert payment receipt first (UNIQUE idempotency_key stops duplicates)
                long paymentId;
                String insertPayment = "INSERT INTO payments (idempotency_key, from_account_id, to_account_id, amount_paise, currency, status) "
                        + "VALUES (?, ?, ?, ?, ?, 'CAPTURED') RETURNING id";
                try (PreparedStatement ps = conn.prepareStatement(insertPayment)) {
                    ps.setString(1, idempotencyKey);
                    ps.setLong(2, fromId);
                    ps.setLong(3, toId);
                    ps.setLong(4, amountPaise);
                    ps.setString(5, currency);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        paymentId = rs.getLong("id");
                    }
                } catch (SQLException e) {
                    if ("23505".equals(e.getSQLState())) {
                        conn.rollback();
                        return false; // Duplicate retry -> safely ignored!
                    }
                    throw e;
                }

                // 3. Update balances (DB CHECK constraint blocks negative balance)
                updateBalance(conn, fromId, -amountPaise);
                updateBalance(conn, toId, amountPaise);

                // 4. Write permanent Double-Entry Ledger rows (DEBIT + CREDIT)
                insertLedgerEntry(conn, paymentId, fromId, "DEBIT", amountPaise);
                insertLedgerEntry(conn, paymentId, toId, "CREDIT", amountPaise);

                conn.commit(); // COMMIT;
                return true;
            } catch (Exception e) {
                conn.rollback(); // ROLLBACK; (all-or-nothing!)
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
}