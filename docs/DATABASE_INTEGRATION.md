# Oracle and MongoDB Integration

## Responsibility boundary

Oracle owns transactional facts: customer identity, vehicle ownership, booking
status, staff, inventory, invoices and payments. MongoDB owns evolving workshop
documents: job cards, technician notes, service history, complaints and diagnostic
summaries.

## Cross-database links

| Oracle source | MongoDB field | Use |
|---|---|---|
| `VEHICLE.vehicle_id` | `job_cards.vehicleId` | Vehicle receiving work |
| `SERVICE_BOOKING.booking_id` | `job_cards.bookingId` | One job card per booking |
| `SPARE_PART.spare_part_id` | `job_cards.parts[].sparePartId` | Parts used and trusted Oracle pricing |
| `TECHNICIAN.technician_id` | `technician_notes.technicianId` | Author of a workshop note |
| `CUSTOMER.customer_id` | `complaints_feedback.customerId` | Customer-care owner |
| `SERVICE_BOOKING.booking_id` | history and diagnostics `bookingId` | Service event correlation |
| MongoDB `job_cards._id` | notes and diagnostics `jobCardId` | Workshop document link |

The Java `OracleReferenceValidator` calls the relevant Spring Data JPA repository
before saving a MongoDB document. Invalid Oracle IDs are rejected with a business
error. Booking/customer/vehicle ownership is also checked in Oracle service methods.
Job-card spare parts are priced from Oracle inventory, totalled in MongoDB, and
converted to Oracle `INVOICE_ITEM` records when an invoice is created from the job card.

## Consistency approach

Oracle and MongoDB do not share a foreign-key engine or a distributed transaction.
The application therefore uses these rules:

1. Oracle master/booking data is committed first.
2. The corresponding MongoDB document is written only after Oracle ID validation.
3. MongoDB unique indexes prevent duplicate job cards and history records per
   booking.
4. Updates are idempotent because records keep stable Oracle IDs and MongoDB `_id`s.
5. Deletions of Oracle parents are restricted when relational dependants exist;
   operational policy forbids deletion while referenced MongoDB documents remain.
6. A production integration should write an Oracle outbox event in the same Oracle
   transaction, process it asynchronously, retry transient MongoDB failures, and
   keep a dead-letter/reconciliation queue.
7. A scheduled reconciliation report should compare MongoDB reference IDs against
   Oracle and flag orphans for repair rather than silently deleting them.

This is deliberate application-level referential integrity, not a claim of an
atomic transaction spanning both databases.
