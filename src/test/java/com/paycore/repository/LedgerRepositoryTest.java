package com.paycore.repository;

import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LedgerRepositoryTest {
    private static final String URL  = "jdbc:postgresql://localhost:5434/paycore";
    private static final String USER = "paycore";
    private static final String PASS = "paycore";

    @Test
    void readsAliceBalanceFromPostgres() throws SQLException {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        assertEquals(73500L, repo.getBalancePaise(1L));
    }

    @Test
    void throwsWhenAccountDoesNotExist() {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        assertThrows(IllegalArgumentException.class, () -> repo.getBalancePaise(999L));
    }
}