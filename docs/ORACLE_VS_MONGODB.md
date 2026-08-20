# Oracle versus MongoDB in M.R.M AutoCare

| Concern | Oracle Database | MongoDB |
|---|---|---|
| Best fit | Financial and operational transactions | Evolving workshop documents |
| Structure | Normalized tables and enforced relationships | Nested arrays and flexible documents |
| Integrity | PK, FK, unique and check constraints | `$jsonSchema`, indexes and service validation |
| Transactions | Strong ACID behavior across related tables | Atomic document writes and multi-document transactions when required |
| Query style | Joins, aggregates, PL/SQL and reporting SQL | Document queries, array predicates and aggregations |
| Schema change | Controlled migration, higher coordination cost | Easier addition of new diagnostic/note fields |
| Duplication | Minimized through normalization | Intentional denormalization can improve reads |
| Scale pattern | Vertical scale and enterprise clustering | Natural horizontal sharding options |

## Why Oracle is used

Vehicle ownership, bookings, inventory, invoices and payments require durable
constraints, precise numeric values, joins and multi-row transactions. PL/SQL also
provides close-to-data procedures, functions, triggers and cursor-based operations.

## Why MongoDB is used

Job cards and diagnostics vary by vehicle, equipment and service type. Arrays of
issues, work performed, codes and recommendations map naturally to documents without
creating many sparse relational child tables. `$jsonSchema` still enforces the
critical identifiers, states and types.

## Weaknesses and controls

- Oracle schema evolution needs migrations; versioned SQL scripts control it.
- MongoDB cannot enforce Oracle foreign keys; the Java service layer validates IDs
  and reconciliation detects drift.
- Cross-database reporting is not a direct join; the application fetches by stable
  IDs or publishes a reporting projection.
- MongoDB flexibility can become inconsistency; strict validators and named indexes
  constrain the accepted shapes.
