# Payment switch

A small switch that sends payments to a bank and never loses track of one.

Run the tests (needs JDK 21+, Maven and Docker running):

    mvn test

## Rules

1. Save the payment before calling the bank.
2. The same idempotency key never charges twice.
3. A payment can only move through allowed statuses.
4. A bank timeout means UNKNOWN, not DECLINED.
5. Money is whole cents in a `long`, never a `double`.

## Progress

- [x] Payment statuses and allowed moves
- [x] Save before send
- [x] Same key charges once
- [x] Timeout becomes UNKNOWN
- [x] Postgres instead of memory, with a unique key
- [ ] Recovery worker for stuck payments
- [ ] Concurrent withdrawals never overdraw an account
- [ ] Reconciliation against the bank's records
- [ ] Spring Boot API and Jenkins pipeline
