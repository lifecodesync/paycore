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
}