package com.paycore.repository;

import com.paycore.domain.TransferResult;
import java.sql.SQLException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LedgerRepositoryTest {
    private static final String URL  = "jdbc:postgresql://localhost:5434/paycore";
    private static final String USER = "paycore";
    private static final String PASS = "paycore";

    @Test
    void readsAliceBalanceFromPostgres() throws SQLException {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        assertTrue(repo.getBalancePaise(1L) >= 0);
    }

    @Test
    void throwsWhenAccountDoesNotExist() {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        assertThrows(IllegalArgumentException.class, () -> repo.getBalancePaise(999L));
    }

    @Test
    void duplicateWebhookEventIsIgnored() throws SQLException {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        repo.transfer("webhook-seed-" + UUID.randomUUID(), 1L, 2L, 100L, "INR");
        String eventId = "evt-" + UUID.randomUUID();

        assertTrue(repo.recordWebhook(eventId, 1L));
        assertFalse(repo.recordWebhook(eventId, 1L));
    }

    @Test
    void transfersAtomicallyAndUpdatesBothBalances() throws SQLException {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        long aliceBefore = repo.getBalancePaise(1L);
        long merchantBefore = repo.getBalancePaise(2L);
        String key = "xfer-" + UUID.randomUUID();

        TransferResult result = repo.transfer(key, 1L, 2L, 1000L, "INR");

        assertEquals(TransferResult.PROCESSED, result);
        assertEquals(aliceBefore - 1000L, repo.getBalancePaise(1L));
        assertEquals(merchantBefore + 1000L, repo.getBalancePaise(2L));
    }

    @Test
    void sameIdempotencyKeyWithSamePayloadIsReplayed() throws SQLException {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        long aliceBefore = repo.getBalancePaise(1L);
        long merchantBefore = repo.getBalancePaise(2L);
        String key = "dup-" + UUID.randomUUID();

        assertEquals(TransferResult.PROCESSED, repo.transfer(key, 1L, 2L, 500L, "INR"));
        assertEquals(TransferResult.REPLAYED, repo.transfer(key, 1L, 2L, 500L, "INR"));
        assertEquals(aliceBefore - 500L, repo.getBalancePaise(1L));
        assertEquals(merchantBefore + 500L, repo.getBalancePaise(2L));
    }

    @Test
    void sameIdempotencyKeyWithDifferentPayloadReturnsConflict() throws SQLException {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        long aliceBefore = repo.getBalancePaise(1L);
        long merchantBefore = repo.getBalancePaise(2L);
        String key = "conflict-" + UUID.randomUUID();

        assertEquals(TransferResult.PROCESSED, repo.transfer(key, 1L, 2L, 500L, "INR"));
        assertEquals(TransferResult.CONFLICT, repo.transfer(key, 1L, 2L, 5000L, "INR"));
        assertEquals(aliceBefore - 500L, repo.getBalancePaise(1L));
        assertEquals(merchantBefore + 500L, repo.getBalancePaise(2L));
    }

    @Test
    void insufficientBalanceRollsBackCompletely() throws SQLException {
        LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
        long merchantBefore = repo.getBalancePaise(2L);
        String key = "over-" + UUID.randomUUID();

        assertThrows(SQLException.class,
                () -> repo.transfer(key, 1L, 2L, 999_999_999L, "INR"));
        assertEquals(merchantBefore, repo.getBalancePaise(2L));
    }
}