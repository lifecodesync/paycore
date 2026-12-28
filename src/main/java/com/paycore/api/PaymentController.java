package com.paycore.api;

import com.paycore.domain.TransferResult;
import com.paycore.repository.LedgerRepository;
import java.sql.SQLException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {
    private final LedgerRepository repo;

    public PaymentController(LedgerRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/accounts/{id}/balance")
    public ResponseEntity<?> getBalance(@PathVariable("id") long id) throws SQLException {
        try {
            long paise = repo.getBalancePaise(id);
            return ResponseEntity.ok(Map.of("accountId", id, "balancePaise", paise));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/payments")
    public ResponseEntity<?> createPayment(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody TransferRequest req
    ) {
        try {
            TransferResult result = repo.transfer(
                    idempotencyKey, req.fromAccountId(), req.toAccountId(), req.amountPaise(), req.currency());

            return switch (result) {
                case PROCESSED -> ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "PROCESSED"));
                case REPLAYED  -> ResponseEntity.ok(Map.of("status", "REPLAYED"));
                case CONFLICT  -> ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("status", "CONFLICT"));
            };
        } catch (IllegalArgumentException e) {
            return ResponseEntity.unprocessableEntity().body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.unprocessableEntity().body(Map.of("error", "Transfer rejected: " + e.getMessage()));
        }
    }
}