db = db.getSiblingDB("autocare_mongodb");

[
  "job_cards",
  "technician_notes",
  "service_history_logs",
  "complaints_feedback",
  "diagnostic_summaries"
].forEach((name) => {
  if (!db.getCollectionNames().includes(name)) {
    db.createCollection(name);
    print("Created collection: " + name);
  }
});
