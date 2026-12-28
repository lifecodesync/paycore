package com.paycore.api;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getBalanceReturnsAccountBalance() throws Exception {
        mockMvc.perform(get("/accounts/1/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1));
    }

    @Test
    void getBalanceReturns404ForMissingAccount() throws Exception {
        mockMvc.perform(get("/accounts/999/balance"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postPaymentReturns201Then200OnReplayAnd409OnConflict() throws Exception {
        String key = "api-" + UUID.randomUUID();
        String body500  = "{\"fromAccountId\":1,\"toAccountId\":2,\"amountPaise\":500,\"currency\":\"INR\"}";
        String body5000 = "{\"fromAccountId\":1,\"toAccountId\":2,\"amountPaise\":5000,\"currency\":\"INR\"}";

        // 1st call -> 201 Created (PROCESSED)
        mockMvc.perform(post("/payments")
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body500))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PROCESSED"));

        // Retry same key + same body -> 200 OK (REPLAYED)
        mockMvc.perform(post("/payments")
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body500))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REPLAYED"));

        // Retry same key + different amount -> 409 Conflict (CONFLICT)
        mockMvc.perform(post("/payments")
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body5000))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value("CONFLICT"));
    }

    @Test
    void postPaymentWithoutIdempotencyKeyReturns422() throws Exception {
        String body = "{\"fromAccountId\":1,\"toAccountId\":2,\"amountPaise\":500,\"currency\":\"INR\"}";

        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void postPaymentWithInsufficientBalanceReturns422() throws Exception {
        String body = "{\"fromAccountId\":1,\"toAccountId\":2,\"amountPaise\":999999999,\"currency\":\"INR\"}";

        mockMvc.perform(post("/payments")
                        .header("Idempotency-Key", "over-" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableEntity());
    }
}