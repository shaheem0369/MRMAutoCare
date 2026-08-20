# Presentation and Viva Guide

Use this as a speaking outline and rewrite it in the group's own words.

1. Problem and selected scenario: digitizing vehicle-service operations.
2. Architecture: Browser → Thymeleaf → Controller → Service → Repository → Oracle
   and MongoDB.
3. ER diagram: explain every cardinality and why invoices/payments are normalized.
4. Oracle demonstration: create a customer, vehicle and booking; show constraints,
   indexes, sequences, a procedure, function, trigger and cursor.
5. MongoDB demonstration: create a job card and note; show arrays, validators and
   indexes.
6. Integration demonstration: attempt a MongoDB job card with a nonexistent Oracle
   vehicle ID and explain why the service rejects it.
7. Business flow: booking → job card → service history/diagnostics → invoice items →
   payment and automatic status update.
8. Tradeoffs: Oracle integrity and transactions versus MongoDB document flexibility.
9. Consistency: validation, unique indexes, idempotency, outbox/retry and
   reconciliation.
10. Backup and recovery: RMAN/Data Pump, MongoDB replica-set backups, restore tests,
    RPO and RTO.

Each group member should be able to identify where data is stored, trace one request
through all application layers, explain at least one PL/SQL object, and discuss why a
distributed transaction was not claimed.
