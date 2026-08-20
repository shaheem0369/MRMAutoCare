db = db.getSiblingDB("autocare_mongodb");

db.job_cards.createIndex({ bookingId: 1 }, { unique: true, name: "uq_job_card_booking" });
db.job_cards.createIndex({ vehicleId: 1, openedAt: -1 }, { name: "ix_job_card_vehicle_date" });
try { db.job_cards.dropIndex("ix_job_card_technician_status"); } catch (e) { /* obsolete index was not present */ }
db.technician_notes.createIndex({ jobCardId: 1, createdAt: -1 }, { name: "ix_note_job_card_date" });
db.technician_notes.createIndex({ technicianId: 1 }, { name: "ix_note_technician" });
db.service_history_logs.createIndex({ vehicleId: 1, serviceDate: -1 }, { name: "ix_history_vehicle_date" });
db.service_history_logs.createIndex({ bookingId: 1 }, { unique: true, name: "uq_history_booking" });
db.complaints_feedback.createIndex({ customerId: 1, createdAt: -1 }, { name: "ix_complaint_customer_date" });
db.complaints_feedback.createIndex({ status: 1, type: 1 }, { name: "ix_complaint_status_type" });
db.diagnostic_summaries.createIndex({ vehicleId: 1, scanDate: -1 }, { name: "ix_diagnostic_vehicle_date" });
db.diagnostic_summaries.createIndex({ healthStatus: 1 }, { name: "ix_diagnostic_health" });

print("MongoDB indexes created.");
