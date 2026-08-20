db = db.getSiblingDB("autocare_mongodb");

function applyValidator(collection, required, properties) {
  db.runCommand({
    collMod: collection,
    validator: { $jsonSchema: { bsonType: "object", required, properties } },
    validationLevel: "strict",
    validationAction: "error"
  });
}

applyValidator("job_cards",
  ["vehicleId", "bookingId", "title", "status", "openedAt", "updatedAt"],
  {
    vehicleId: { bsonType: "long", minimum: NumberLong(1) },
    bookingId: { bsonType: "long", minimum: NumberLong(1) },
    title: { bsonType: "string", minLength: 2 },
    reportedIssues: { bsonType: "array", items: { bsonType: "string" } },
    workPerformed: { bsonType: "array", items: { bsonType: "string" } },
    parts: { bsonType: "array", items: { bsonType: "object", required: ["sparePartId", "partCode", "partName", "quantity", "unitPrice", "lineTotal"], properties: {
      sparePartId: { bsonType: "long", minimum: NumberLong(1) },
      partCode: { bsonType: "string" },
      partName: { bsonType: "string" },
      quantity: { bsonType: "int", minimum: 1 },
      unitPrice: { bsonType: "decimal" },
      lineTotal: { bsonType: "decimal" }
    }}},
    partsTotal: { bsonType: "decimal" },
    status: { enum: ["OPEN", "IN_PROGRESS", "WAITING_FOR_PARTS", "COMPLETED", "CANCELLED"] },
    openedAt: { bsonType: "date" },
    completedAt: { bsonType: ["date", "null"] },
    updatedAt: { bsonType: "date" }
  });

applyValidator("technician_notes",
  ["jobCardId", "technicianId", "note", "createdAt"],
  {
    jobCardId: { bsonType: "objectId" },
    technicianId: { bsonType: "long", minimum: NumberLong(1) },
    note: { bsonType: "string", minLength: 2 },
    category: { enum: ["INSPECTION", "REPAIR", "TEST", "RECOMMENDATION", "GENERAL"] },
    privateNote: { bsonType: "bool" },
    createdAt: { bsonType: "date" }
  });

applyValidator("service_history_logs",
  ["vehicleId", "bookingId", "serviceDate", "summary", "odometer", "createdAt"],
  {
    vehicleId: { bsonType: "long", minimum: NumberLong(1) },
    bookingId: { bsonType: "long", minimum: NumberLong(1) },
    serviceDate: { bsonType: "date" },
    summary: { bsonType: "string", minLength: 2 },
    services: { bsonType: "array", items: { bsonType: "string" } },
    partsUsed: { bsonType: "array", items: { bsonType: "string" } },
    odometer: { bsonType: "long", minimum: NumberLong(0) },
    nextServiceDue: { bsonType: ["date", "null"] },
    createdAt: { bsonType: "date" }
  });

applyValidator("complaints_feedback",
  ["customerId", "type", "subject", "message", "status", "createdAt", "updatedAt"],
  {
    customerId: { bsonType: "long", minimum: NumberLong(1) },
    vehicleId: { bsonType: ["long", "null"] },
    bookingId: { bsonType: ["long", "null"] },
    type: { enum: ["COMPLAINT", "FEEDBACK"] },
    subject: { bsonType: "string", minLength: 2 },
    message: { bsonType: "string", minLength: 2 },
    rating: { bsonType: ["int", "null"], minimum: 1, maximum: 5 },
    status: { enum: ["OPEN", "IN_REVIEW", "RESOLVED", "CLOSED"] },
    resolution: { bsonType: ["string", "null"] },
    createdAt: { bsonType: "date" },
    updatedAt: { bsonType: "date" }
  });

applyValidator("diagnostic_summaries",
  ["vehicleId", "bookingId", "scanDate", "healthStatus", "createdAt"],
  {
    vehicleId: { bsonType: "long", minimum: NumberLong(1) },
    bookingId: { bsonType: "long", minimum: NumberLong(1) },
    jobCardId: { bsonType: ["objectId", "null"] },
    scanDate: { bsonType: "date" },
    odometer: { bsonType: "long", minimum: NumberLong(0) },
    diagnosticCodes: { bsonType: "array", items: { bsonType: "string" } },
    observations: { bsonType: "array", items: { bsonType: "string" } },
    recommendedActions: { bsonType: "array", items: { bsonType: "string" } },
    healthStatus: { enum: ["GOOD", "ATTENTION", "CRITICAL"] },
    createdAt: { bsonType: "date" }
  });

print("MongoDB schema validation applied.");
