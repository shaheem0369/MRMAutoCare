db = db.getSiblingDB("autocare_mongodb");

db.job_cards.deleteMany({ sampleKey: { $exists: true } });
db.technician_notes.deleteMany({ sampleKey: { $exists: true } });
db.service_history_logs.deleteMany({ sampleKey: { $exists: true } });
db.complaints_feedback.deleteMany({ sampleKey: { $exists: true } });
db.diagnostic_summaries.deleteMany({ sampleKey: { $exists: true } });

const jobCardId = ObjectId();

db.job_cards.insertOne({
  _id: jobCardId,
  sampleKey: "JOB-1003",
  vehicleId: NumberLong(1003),
  bookingId: NumberLong(1003),
  title: "Brake vibration inspection",
  reportedIssues: ["Steering vibration while braking", "Squeal from front axle"],
  workPerformed: ["Inspected front braking system", "Replaced front brake pads", "Road tested vehicle"],
  parts: [{ sparePartId: NumberLong(1001), partCode: "PAD-FR-HON", partName: "Front brake pad set", quantity: NumberInt(1), unitPrice: NumberDecimal("18500.00"), lineTotal: NumberDecimal("18500.00") }],
  partsTotal: NumberDecimal("18500.00"),
  status: "COMPLETED",
  openedAt: new Date(Date.now() - 10 * 86400000),
  completedAt: new Date(Date.now() - 9 * 86400000),
  updatedAt: new Date(Date.now() - 9 * 86400000)
});

db.technician_notes.insertOne({
  sampleKey: "NOTE-1003",
  jobCardId,
  technicianId: NumberLong(1001),
  note: "Front pads were below the safe service limit. Discs remain within specification.",
  category: "INSPECTION",
  privateNote: false,
  createdAt: new Date(Date.now() - 10 * 86400000)
});

db.service_history_logs.insertOne({
  sampleKey: "HISTORY-1003",
  vehicleId: NumberLong(1003),
  bookingId: NumberLong(1003),
  serviceDate: new Date(Date.now() - 9 * 86400000),
  summary: "Front brake service completed",
  services: ["Brake inspection", "Front pad replacement", "Road test"],
  partsUsed: ["PAD-FR-HON x 1"],
  odometer: NumberLong(35900),
  nextServiceDue: new Date(Date.now() + 171 * 86400000),
  createdAt: new Date(Date.now() - 9 * 86400000)
});

db.complaints_feedback.insertOne({
  sampleKey: "FEEDBACK-1003",
  customerId: NumberLong(1003),
  vehicleId: NumberLong(1003),
  bookingId: NumberLong(1003),
  type: "FEEDBACK",
  subject: "Brake service experience",
  message: "Clear explanation and the vehicle was delivered on time.",
  rating: NumberInt(5),
  status: "CLOSED",
  resolution: "Thanked customer for the feedback.",
  createdAt: new Date(Date.now() - 8 * 86400000),
  updatedAt: new Date(Date.now() - 8 * 86400000)
});

db.diagnostic_summaries.insertOne({
  sampleKey: "DIAG-1003",
  vehicleId: NumberLong(1003),
  bookingId: NumberLong(1003),
  jobCardId,
  scanDate: new Date(Date.now() - 10 * 86400000),
  odometer: NumberLong(35900),
  diagnosticCodes: [],
  observations: ["No active powertrain codes", "Front brake pads below service limit"],
  recommendedActions: ["Replace front brake pads", "Reinspect at next scheduled service"],
  healthStatus: "GOOD",
  createdAt: new Date(Date.now() - 10 * 86400000)
});

print("Linked MongoDB sample data inserted.");
