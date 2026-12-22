package com.paycore.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PaymentStatusTest {

    @Test
    void createdTransitions() {
        assertTrue(PaymentStatus.CREATED.canTransitionTo(PaymentStatus.AUTHORIZED));
        assertTrue(PaymentStatus.CREATED.canTransitionTo(PaymentStatus.FAILED));
        assertFalse(PaymentStatus.CREATED.canTransitionTo(PaymentStatus.CAPTURED));
        assertFalse(PaymentStatus.CREATED.canTransitionTo(PaymentStatus.SETTLED));
        assertFalse(PaymentStatus.CREATED.canTransitionTo(PaymentStatus.REFUNDED));
    }

    @Test
    void authorizedTransitions() {
        assertTrue(PaymentStatus.AUTHORIZED.canTransitionTo(PaymentStatus.CAPTURED));
        assertTrue(PaymentStatus.AUTHORIZED.canTransitionTo(PaymentStatus.FAILED));
        assertFalse(PaymentStatus.AUTHORIZED.canTransitionTo(PaymentStatus.CREATED));
        assertFalse(PaymentStatus.AUTHORIZED.canTransitionTo(PaymentStatus.SETTLED));
        assertFalse(PaymentStatus.AUTHORIZED.canTransitionTo(PaymentStatus.REFUNDED));
    }

    @Test
    void capturedTransitions() {
        assertTrue(PaymentStatus.CAPTURED.canTransitionTo(PaymentStatus.SETTLED));
        assertTrue(PaymentStatus.CAPTURED.canTransitionTo(PaymentStatus.REFUNDED));
        assertFalse(PaymentStatus.CAPTURED.canTransitionTo(PaymentStatus.CREATED));
        assertFalse(PaymentStatus.CAPTURED.canTransitionTo(PaymentStatus.AUTHORIZED));
        assertFalse(PaymentStatus.CAPTURED.canTransitionTo(PaymentStatus.FAILED));
    }

    @Test
    void settledTransitions() {
        assertTrue(PaymentStatus.SETTLED.canTransitionTo(PaymentStatus.REFUNDED));
        assertFalse(PaymentStatus.SETTLED.canTransitionTo(PaymentStatus.CREATED));
        assertFalse(PaymentStatus.SETTLED.canTransitionTo(PaymentStatus.AUTHORIZED));
        assertFalse(PaymentStatus.SETTLED.canTransitionTo(PaymentStatus.CAPTURED));
        assertFalse(PaymentStatus.SETTLED.canTransitionTo(PaymentStatus.FAILED));
    }

    @Test
    void terminalStatesCannotTransitionAnywhere() {
        assertFalse(PaymentStatus.FAILED.canTransitionTo(PaymentStatus.CREATED));
        assertFalse(PaymentStatus.FAILED.canTransitionTo(PaymentStatus.AUTHORIZED));
        assertFalse(PaymentStatus.FAILED.canTransitionTo(PaymentStatus.CAPTURED));
        assertFalse(PaymentStatus.FAILED.canTransitionTo(PaymentStatus.SETTLED));
        assertFalse(PaymentStatus.FAILED.canTransitionTo(PaymentStatus.REFUNDED));

        assertFalse(PaymentStatus.REFUNDED.canTransitionTo(PaymentStatus.CREATED));
        assertFalse(PaymentStatus.REFUNDED.canTransitionTo(PaymentStatus.AUTHORIZED));
        assertFalse(PaymentStatus.REFUNDED.canTransitionTo(PaymentStatus.CAPTURED));
        assertFalse(PaymentStatus.REFUNDED.canTransitionTo(PaymentStatus.SETTLED));
        assertFalse(PaymentStatus.REFUNDED.canTransitionTo(PaymentStatus.FAILED));
    }

    @Test
    void nullNextStateReturnsFalse() {
        assertFalse(PaymentStatus.CREATED.canTransitionTo(null));
        assertFalse(PaymentStatus.CAPTURED.canTransitionTo(null));
    }
}