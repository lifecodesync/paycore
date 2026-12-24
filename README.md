# PayCore — Idempotent Payment & Double-Entry Ledger Engine

A **Java 21 + PostgreSQL 16** backend payment engine focused on **correctness under retries, concurrency, and failure**—built with clean layering, database-level invariants, and automated JUnit 5 tests.

> **Status:** Core Domain, Service, Concurrency, PostgreSQL Persistence, Payload-Aware Idempotency, and Reconciliation layers are complete and verified (**37/37 automated tests passing**, including live Docker PostgreSQL integration tests).

---

## Why PayCore?

Most sample apps ignore the bugs that break real financial systems. PayCore is built directly around them:

| Problem | How PayCore Solves It | Verified Proof |
|---|---|---|
| **Floating-point rounding drift** | All amounts stored as exact integer `long paise` (`BIGINT` in PostgreSQL) with `Math.addExact` / `Math.subtractExact` | `MoneyTest` (`2/2`) |
| **Illegal payment state jumps** | Closed `PaymentStatus` `enum` state machine (`CREATED → AUTHORIZED → CAPTURED → SETTLED / FAILED / REFUNDED`) | `PaymentStatusTest` (`6/6`) |
| **Single-JVM race conditions** | Immutable `Money` + `synchronized` access on mutable `Wallet` | 50-thread test lost **₹29,853** without lock (`2,014,700` vs `5,000,000`), restored to **exact `5,000,000`** with `synchronized` |
| **Deadlocks on opposite transfers** | Deterministic lock ordering (`min(id) → max(id)`) in both Java (`TransferService`) and PostgreSQL (`SELECT ... FOR UPDATE`) | 100 opposite-direction threads complete with zero deadlock and total balance conserved |
| **Duplicate charges, payload mismatch & webhooks** | `UNIQUE idempotency_key` + `SHA-256` `request_fingerprint` (`PROCESSED` / `REPLAYED` / `CONFLICT`) and `PRIMARY KEY event_id` on `processed_events` inside atomic DB transactions (`SQLState 23505`) | `LedgerRepositoryTest` (`7/7` live against PostgreSQL 16) |
| **Ledger vs gateway drift** | `O(n)` `ReconciliationService` using `Map<String, List<SettlementRecord>>` to flag duplicates, missing records, amount/currency mismatches, and fee mismatches | `ReconciliationServiceTest` (`6/6`) |
| **Slow ledger history queries** | Composite B-Tree index `(account_id, created_at DESC)` | 100,002-row `EXPLAIN ANALYZE`: **`17.326 ms` (`Seq Scan`) → `0.157 ms` (`Index Scan`, ~110× faster)** |

---

## Architecture

```text
src/main/java/com/paycore/
├── domain/                     # Pure business objects & invariants
│   ├── Money.java              # Immutable long paise + currency, overflow-safe add/subtract
│   ├── Wallet.java             # Synchronized mutable balance holder
│   ├── PaymentStatus.java      # 6-state enum with legal transition rules
│   ├── TransferResult.java     # PROCESSED / REPLAYED / CONFLICT idempotency outcome
│   ├── ReconciliationStatus.java # 6-state audit flag enum
│   └── SettlementRecord.java   # Immutable Java 21 record (providerRef, gross, fee, net, currency)
├── service/                    # Workflows & gateway abstractions
│   ├── PaymentGateway.java     # Interface contract: charge(Money) -> boolean
│   ├── UpiGateway.java         # INR limit enforcement (₹1,00,000)
│   ├── CardGateway.java        # INR/USD only, ₹5,00,000 limit
│   ├── PaymentService.java     # Dependency-injected workflow (state check before gateway call)
│   ├── TransferService.java    # Deadlock-free two-wallet transfer (min id -> max id)
│   └── ReconciliationService.java # O(n) ledger vs gateway audit comparator (preserves duplicates)
└── repository/                 # PostgreSQL persistence (JDBC)
    └── LedgerRepository.java   # Atomic double-entry transfer, SHA-256 idempotency, row locks, webhook dedup

sql/
└── schema.sql               # PostgreSQL schema (CHECK/UNIQUE constraints + B-Tree index)
```

---

## How to Run Locally

**Prerequisites:** JDK 21+, Maven 3.9+, Docker Desktop.

```powershell
# 1. Start PostgreSQL 16 in Docker (mapped to port 5434)
docker run -d --name paycore-db -e POSTGRES_USER=paycore -e POSTGRES_PASSWORD=paycore -e POSTGRES_DB=paycore -p 5434:5432 postgres:16-alpine

# 2. Apply schema (tables, CHECK/UNIQUE constraints, B-Tree index)
Get-Content sql\schema.sql | docker exec -i paycore-db psql -U paycore -d paycore

# 3. Seed two test accounts (Alice = id 1, Merchant = id 2)
docker exec -i paycore-db psql -U paycore -d paycore -c "INSERT INTO accounts (owner_name, currency, balance_paise) VALUES ('Alice', 'INR', 100000), ('Merchant', 'INR', 0);"

# 4. Run all 37 unit + integration tests
mvn test
```

---

## Roadmap (Next)
- REST API layer (`POST /payments`, `POST /webhooks`, `Idempotency-Key` header, HTTP `200`/`409`/`422`)
- `GatewayRouter` (lowest-cost healthy rail routing with `UNKNOWN_OUTCOME` handling)
- GitHub Actions CI + `docker-compose.yml`
- 45-second live demo video

---

**Built by [Brahmee Bagade](https://www.linkedin.com/in/brahmee-bagade)** • Java 21 • PostgreSQL • Fintech Systems
