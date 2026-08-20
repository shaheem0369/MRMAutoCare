db = db.getSiblingDB("autocare_mongodb");

print("=== Open job cards ===");
db.job_cards.find({ status: { $in: ["OPEN", "IN_PROGRESS", "WAITING_FOR_PARTS"] } }).sort({ openedAt: 1 });

print("=== Complete history for Oracle vehicle 1003 ===");
db.service_history_logs.find({ vehicleId: NumberLong(1003) }).sort({ serviceDate: -1 });

print("=== Unresolved complaints ===");
db.complaints_feedback.find({ type: "COMPLAINT", status: { $nin: ["RESOLVED", "CLOSED"] } });

print("=== Diagnostics requiring attention ===");
db.diagnostic_summaries.find({ healthStatus: { $in: ["ATTENTION", "CRITICAL"] } }).sort({ scanDate: -1 });

// CRUD examples
const demonstration = db.complaints_feedback.insertOne({
  customerId: NumberLong(1001),
  vehicleId: NumberLong(1001),
  bookingId: null,
  type: "FEEDBACK",
  subject: "CRUD demonstration",
  message: "Temporary record created by 05_queries.js",
  rating: NumberInt(4),
  status: "OPEN",
  resolution: null,
  createdAt: new Date(),
  updatedAt: new Date()
});
db.complaints_feedback.updateOne({ _id: demonstration.insertedId }, { $set: { status: "CLOSED", updatedAt: new Date() } });
db.complaints_feedback.findOne({ _id: demonstration.insertedId });
db.complaints_feedback.deleteOne({ _id: demonstration.insertedId });
