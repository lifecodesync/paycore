package com.paycore.domain;

public enum PaymentStatus {
    CREATED,                       
    AUTHORIZED,
    CAPTURED,
    SETTLED,
    FAILED,
    REFUNDED;                     

    public boolean canTransitionTo(PaymentStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case CREATED          -> next == AUTHORIZED || next == FAILED;
            case AUTHORIZED       -> next == CAPTURED   || next == FAILED;
            case CAPTURED         -> next == SETTLED    || next == REFUNDED;
            case SETTLED          -> next == REFUNDED;
            case FAILED, REFUNDED -> false;
        };                         // Semicolon required because 'return switch ...;' ends a statement!
    }
}