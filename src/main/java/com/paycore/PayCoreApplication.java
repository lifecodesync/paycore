package com.paycore;

import com.paycore.repository.LedgerRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PayCoreApplication {

    @Bean
    public LedgerRepository ledgerRepository() {
        String url  = System.getenv().getOrDefault("PAYCORE_DB_URL",  "jdbc:postgresql://localhost:5434/paycore");
        String user = System.getenv().getOrDefault("PAYCORE_DB_USER", "paycore");
        String pass = System.getenv().getOrDefault("PAYCORE_DB_PASS", "paycore");
        return new LedgerRepository(url, user, pass);
    }

    public static void main(String[] args) {
        SpringApplication.run(PayCoreApplication.class, args);
    }
}