# PayCore — 45-Day Production Roadmap & Performance Tracker

> **Target:** Top-tier Backend Internships / 40–60 LPA SDE-1 Bar (Stripe, Databricks, Rippling, Uber, Atlassian, Razorpay, CRED)  
> **Primary Project:** `PayCore` (`PayLedger` + `PayFlow`)  
> **Secondary Project:** `Traceo` (Stealth / Early-Stage Product — engineering bullets only)  
> **DSA Language:** Python | **Backend / LLD / Concurrency Language:** Java 21

---

## 1. Live Performance & Weak-Spot Tracker (Updated Daily by Mentor)

| Metric | Current Status | Notes / Action Needed |
| :--- | :--- | :--- |
| **Current Day** | Day 1 (Starting) | — |
| **Daily Quiz Average** | — / 10 | Starts Day 2 |
| **DSA Fluency** | Beginner (Logic OK, Code Translation Weak) | Use 3-step method: Idea/Complexity → 4-line English → Python |
| **Weak Spots Exposed** | • Translating logic to Python syntax | Focus on `set`, `dict`, `enumerate`, `while` two-pointer muscle memory |
| **Cold Redo Queue (Day +3 / +7)** | *Empty* | Problems needing help get queued here automatically |

### Daily Performance Log
| Day | Quiz Score | DSA Solved (Solo / Assisted) | Build Status | Weak Spots Exposed & Next Focus |
| :--- | :--- | :--- | :--- | :--- |
| **Day 1** | — | Pending | Pending | Baseline: focus on Python syntax translation + `long paise` |

---

## 2. Daily Loop Checklist (Every Day)
- [ ] **10-Q Warm-up Quiz** on yesterday's concepts + 1 DSA pattern
- [ ] **Concept Lesson** (What it is → Fintech failure → Real-world use → Explain back in 3 sentences)
- [ ] **DSA (3–5 problems):** Idea/Complexity → 4-line English steps → Python code (no AI autocomplete)
- [ ] **Cold Redo Check:** Re-solve any failed problems from Day -3 and Day -7
- [ ] **Build (`PayCore`):** Code today's feature + unit/integration tests + push to GitHub branch/PR
- [ ] **Daily Close:** 5-line recap in `notes/dayNN.md` + answer 3 interview questions aloud

---

## 3. `PayCore` Production Build Checklist

### Week 1 — Java Concurrency & Postgres Foundations
- [ ] **Day 1:** GitHub profile README + `paycore` Maven/Java 21 repo + `Money` class (`long paise`, `Math.addExact`/`subtractExact`, JUnit 5 tests)
- [ ] **Day 2:** `AccountType` (`ASSET`, `LIABILITY`, `REVENUE`, `EXPENSE`), `Account`, immutable `Transaction` record
- [ ] **Day 3:** In-memory ledger (`transfer`, `history`, `InsufficientFundsException`)
- [ ] **Day 4:** 100-thread transfer test: reproduce lost update → fix → reproduce deadlock → fix with lock ordering
- [ ] **Day 5:** Rewrite with `ExecutorService`, `ReentrantLock`, `AtomicLong`; assert total money conserved
- [ ] **Day 6:** Postgres double-entry schema (`accounts`, `journal_entries`, `postings`, `CHECK` constraints) + reproduce lost update in `psql`
- [ ] **Day 7:** JDBC transfer with ordered row locks + Week 1 README + **LinkedIn Post #1**

### Week 2 — `PayLedger` (Spring Boot 3 + Idempotency + Security)
- [ ] **Day 8:** Init `payledger` (Boot 3), Docker Compose (Postgres), Flyway migration, HikariCP config
- [ ] **Day 9:** `POST /accounts`, `GET /accounts/{id}`, cursor-paginated postings, `@ControllerAdvice` error JSON
- [ ] **Day 10:** `Account`, `JournalEntry`, `Posting` entities; reject any entry whose postings don't sum to `0`
- [ ] **Day 11:** `POST /transfers` with **deterministic ID lock ordering** (`min(id)` → `max(id)`) + 100-thread Testcontainers proof
- [ ] **Day 12:** Stripe-style `Idempotency-Key` (`200` replay, `422` body mismatch, `409` in-flight duplicate)
- [ ] **Day 13:** Spring Security + JWT + BCrypt + RBAC (`USER`, `MERCHANT`, `ADMIN` reversal endpoint)
- [ ] **Day 14:** All `PayLedger` invariants green + README design decisions + **Resume v1** + **LinkedIn Post #2**

### Week 3 — `PayFlow`, Kafka, Outbox, Redis & Reconciliation
- [ ] **Day 15:** Init `payflow` + Payment state machine (`CREATED → AUTHORIZED → CAPTURED → PARTIALLY_REFUNDED → REFUNDED / FAILED`) + fee split
- [ ] **Day 16:** Mock Bank (random timeouts/dupes) + Resilience4j + `FOR UPDATE SKIP LOCKED` status poller
- [ ] **Day 17:** Kafka in Compose + `PayFlow` emits `PaymentCaptured` → `PayLedger` consumes + dedups via `processed_events`
- [ ] **Day 18:** Transactional Outbox (`FOR UPDATE SKIP LOCKED`) + **kill Kafka mid-flow & restart = 0 lost events**
- [ ] **Day 19:** HMAC-SHA256 webhooks (`t=...,v1=...` + 5-min replay check) + exponential backoff + jitter
- [ ] **Day 20:** Redis Token Bucket rate limiter (`POST /payments`) + cache-aside status reads
- [ ] **Day 21:** T+1 CSV Reconciliation job (`MATCHED / MISMATCH / MISSING`) + **LinkedIn Post #3**

### Week 4 — Observability, k6, CI/CD, Machine Coding & HLD
- [ ] **Day 22:** Correlation/Trace ID (`API → Kafka → PayLedger`) + Actuator/Micrometer + **k6 load test** (record TPS & p95/p99)
- [ ] **Day 23:** GitHub Actions CI green on every push + 2-min architecture/demo video
- [ ] **Day 24:** Timed Drill: **Splitwise (90 min)** + **Stripe Practical Coding #1**
- [ ] **Day 25:** Timed Drills: **Thread-safe Rate Limiter + Blocking Queue (60 min)** & **In-Memory DB with Secondary Indexes (90 min)**
- [ ] **Day 26:** HLD Day 1 (Distributed Rate Limiter + Payment Gateway) + **Stripe Practical Coding #2**
- [ ] **Day 27:** HLD Day 2 (Webhook Delivery at Scale + Sharding/Consistent Hashing)
- [ ] **Day 28:** Finalize `PayCore` README (architecture diagram + k6 numbers) + **LinkedIn Post #4**

---

## 4. Interview-Proofing & Career Checklist (Days 29–45)
- [ ] **Days 29–33:** 1-page cheat sheets for OS, DBMS (MVCC, B+ trees, isolation), Networks (TCP/TLS/HTTP2), JVM/GC
- [ ] **Days 34–40:** 2 timed Medium-Hards/day (35 min, aloud) + 2 more machine-coding drills
- [ ] **Days 41–45:** 3 full mock loops (DSA, Machine Coding + Review, HLD + `PayCore` deep-dive + Behavioral STAR)
- [ ] **Traceo (Project #2):** 3 engineering-focused resume bullets written (no proprietary business details leaked)
- [ ] **Resume:** 1-page single-column LaTeX PDF finalized with real k6/concurrency numbers
- [ ] **Applications:** Internship & referral tracker created + **20 targeted engineer referral DMs** sent
