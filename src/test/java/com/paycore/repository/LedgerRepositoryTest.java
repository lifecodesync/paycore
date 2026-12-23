package com.paycore.repository;

import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

    boolean processed = repo.transfer(key, 1L, 2L, 1000L, "INR");

    assertTrue(processed);
    assertEquals(aliceBefore - 1000L, repo.getBalancePaise(1L));
    assertEquals(merchantBefore + 1000L, repo.getBalancePaise(2L));
}

@Test
void duplicateIdempotencyKeyNeverDoubleCharges() throws SQLException {
    LedgerRepository repo = new LedgerRepository(URL, USER, PASS);
    long aliceBefore = repo.getBalancePaise(1L);
    long merchantBefore = repo.getBalancePaise(2L);
    String key = "dup-" + UUID.randomUUID();

    assertTrue(repo.transfer(key, 1L, 2L, 500L, "INR"));   // 1st -> processed
    assertFalse(repo.transfer(key, 1L, 2L, 500L, "INR"));  // 2nd -> blocked!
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
    assertEquals(merchantBefore, repo.getBalancePaise(2L)); // unchanged!
}
}