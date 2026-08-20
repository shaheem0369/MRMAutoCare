// Run with: mongosh "mongodb://localhost:27017" 01_create_database.js
db = db.getSiblingDB("autocare_mongodb");

db.createCollection("_database_metadata");
db._database_metadata.updateOne(
  { _id: "autocare-schema" },
  {
    $set: {
      application: "M.R.M AutoCare",
      schemaVersion: 1,
      oracleService: "XEPDB1",
      updatedAt: new Date()
    }
  },
  { upsert: true }
);

print("Using database: " + db.getName());
