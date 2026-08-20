package com.mrmautocare.config;

import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Component
@Order(10)
public class MongoSchemaInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(MongoSchemaInitializer.class);
    private final MongoTemplate mongo;

    @Value("${mrmautocare.mongodb.initialize-schema:true}")
    private boolean initializeSchema;
    @Value("${mrmautocare.database.seed-sample-data:false}")
    private boolean seedSampleData;

    public MongoSchemaInitializer(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!initializeSchema) return;
        try {
            createIfMissing("job_cards");
            createIfMissing("technician_notes");
            createIfMissing("service_history_logs");
            createIfMissing("complaints_feedback");
            createIfMissing("diagnostic_summaries");

            validator("job_cards", """
                {"$jsonSchema":{"bsonType":"object","required":["vehicleId","bookingId","title","status","openedAt","updatedAt"],"properties":{
                  "vehicleId":{"bsonType":"long"},"bookingId":{"bsonType":"long"},
                  "title":{"bsonType":"string","minLength":2},"reportedIssues":{"bsonType":"array","items":{"bsonType":"string"}},
                  "workPerformed":{"bsonType":"array","items":{"bsonType":"string"}},
                  "parts":{"bsonType":"array","items":{"bsonType":"object","required":["sparePartId","partCode","partName","quantity","unitPrice","lineTotal"],"properties":{
                    "sparePartId":{"bsonType":"long"},"partCode":{"bsonType":"string"},"partName":{"bsonType":"string"},"quantity":{"bsonType":"int","minimum":1},
                    "unitPrice":{"bsonType":"decimal"},"lineTotal":{"bsonType":"decimal"}}}},"partsTotal":{"bsonType":"decimal"},
                  "status":{"enum":["OPEN","IN_PROGRESS","WAITING_FOR_PARTS","COMPLETED","CANCELLED"]},
                  "openedAt":{"bsonType":"date"},"completedAt":{"bsonType":["date","null"]},"updatedAt":{"bsonType":"date"}}}}
                """);
            validator("technician_notes", """
                {"$jsonSchema":{"bsonType":"object","required":["jobCardId","technicianId","note","category","privateNote","createdAt"],"properties":{
                  "jobCardId":{"bsonType":"objectId"},"technicianId":{"bsonType":"long"},"note":{"bsonType":"string","minLength":2},
                  "category":{"enum":["INSPECTION","REPAIR","TEST","RECOMMENDATION","GENERAL"]},"privateNote":{"bsonType":"bool"},"createdAt":{"bsonType":"date"}}}}
                """);
            validator("service_history_logs", """
                {"$jsonSchema":{"bsonType":"object","required":["vehicleId","bookingId","serviceDate","summary","odometer","createdAt"],"properties":{
                  "vehicleId":{"bsonType":"long"},"bookingId":{"bsonType":"long"},"serviceDate":{"bsonType":"date"},"summary":{"bsonType":"string","minLength":2},
                  "services":{"bsonType":"array","items":{"bsonType":"string"}},"partsUsed":{"bsonType":"array","items":{"bsonType":"string"}},
                  "odometer":{"bsonType":"long"},"nextServiceDue":{"bsonType":["date","null"]},"createdAt":{"bsonType":"date"}}}}
                """);
            validator("complaints_feedback", """
                {"$jsonSchema":{"bsonType":"object","required":["customerId","type","subject","message","status","createdAt","updatedAt"],"properties":{
                  "customerId":{"bsonType":"long"},"vehicleId":{"bsonType":["long","null"]},"bookingId":{"bsonType":["long","null"]},
                  "type":{"enum":["COMPLAINT","FEEDBACK"]},"subject":{"bsonType":"string","minLength":2},"message":{"bsonType":"string","minLength":2},
                  "rating":{"bsonType":["int","null"],"minimum":1,"maximum":5},"status":{"enum":["OPEN","IN_REVIEW","RESOLVED","CLOSED"]},
                  "resolution":{"bsonType":["string","null"]},"createdAt":{"bsonType":"date"},"updatedAt":{"bsonType":"date"}}}}
                """);
            validator("diagnostic_summaries", """
                {"$jsonSchema":{"bsonType":"object","required":["vehicleId","bookingId","scanDate","odometer","healthStatus","createdAt"],"properties":{
                  "vehicleId":{"bsonType":"long"},"bookingId":{"bsonType":"long"},"jobCardId":{"bsonType":["objectId","null"]},"scanDate":{"bsonType":"date"},"odometer":{"bsonType":"long"},
                  "diagnosticCodes":{"bsonType":"array","items":{"bsonType":"string"}},"observations":{"bsonType":"array","items":{"bsonType":"string"}},
                  "recommendedActions":{"bsonType":"array","items":{"bsonType":"string"}},"healthStatus":{"enum":["GOOD","ATTENTION","CRITICAL"]},"createdAt":{"bsonType":"date"}}}}
                """);

            ensureIndexes();
            if (seedSampleData) seedIfEmpty();
            log.info("MongoDB collections, validators and indexes are ready in {}.", mongo.getDb().getName());
        } catch (Exception ex) {
            log.warn("MongoDB schema initialization was skipped: {}", ex.getMessage());
        }
    }

    private void createIfMissing(String name) {
        if (!mongo.collectionExists(name)) mongo.createCollection(name);
    }

    private void validator(String collection, String validatorJson) {
        mongo.executeCommand(new Document("collMod", collection)
                .append("validator", Document.parse(validatorJson))
                .append("validationLevel", "strict")
                .append("validationAction", "error"));
    }

    private void ensureIndexes() {
        dropIndexIfExists("job_cards", "ix_job_card_technician_status");
        mongo.getCollection("job_cards").createIndex(new Document("bookingId", 1), new com.mongodb.client.model.IndexOptions().name("uq_job_card_booking").unique(true));
        mongo.getCollection("job_cards").createIndex(new Document("vehicleId", 1).append("openedAt", -1), new com.mongodb.client.model.IndexOptions().name("ix_job_card_vehicle_date"));
        mongo.getCollection("technician_notes").createIndex(new Document("jobCardId", 1).append("createdAt", -1), new com.mongodb.client.model.IndexOptions().name("ix_note_job_card_date"));
        mongo.getCollection("service_history_logs").createIndex(new Document("bookingId", 1), new com.mongodb.client.model.IndexOptions().name("uq_history_booking").unique(true));
        mongo.getCollection("service_history_logs").createIndex(new Document("vehicleId", 1).append("serviceDate", -1), new com.mongodb.client.model.IndexOptions().name("ix_history_vehicle_date"));
        mongo.getCollection("complaints_feedback").createIndex(new Document("customerId", 1).append("createdAt", -1), new com.mongodb.client.model.IndexOptions().name("ix_complaint_customer_date"));
        mongo.getCollection("diagnostic_summaries").createIndex(new Document("vehicleId", 1).append("scanDate", -1), new com.mongodb.client.model.IndexOptions().name("ix_diagnostic_vehicle_date"));
    }

    private void dropIndexIfExists(String collection, String indexName) {
        for (Document index : mongo.getCollection(collection).listIndexes()) {
            if (indexName.equals(index.getString("name"))) {
                mongo.getCollection(collection).dropIndex(indexName);
                return;
            }
        }
    }

    private void seedIfEmpty() {
        MongoCollection<Document> jobs = mongo.getCollection("job_cards");
        if (jobs.countDocuments() > 0) return;
        Instant now = Instant.now();
        ObjectId jobId = new ObjectId();
        Document samplePart = new Document("sparePartId", 1001L).append("partCode", "PAD-FR-HON")
                .append("partName", "Front brake pad set").append("quantity", 1)
                .append("unitPrice", Decimal128.parse("18500.00")).append("lineTotal", Decimal128.parse("18500.00"));
        jobs.insertOne(new Document("_id", jobId)
                .append("vehicleId", 1003L).append("bookingId", 1003L)
                .append("title", "Brake vibration inspection")
                .append("reportedIssues", List.of("Steering vibration while braking", "Squeal from front axle"))
                .append("workPerformed", List.of("Inspected front braking system", "Replaced front brake pads", "Road tested vehicle"))
                .append("parts", List.of(samplePart)).append("partsTotal", Decimal128.parse("18500.00"))
                .append("status", "COMPLETED").append("openedAt", date(now.minus(10, ChronoUnit.DAYS)))
                .append("completedAt", date(now.minus(9, ChronoUnit.DAYS))).append("updatedAt", date(now.minus(9, ChronoUnit.DAYS))));
        mongo.getCollection("technician_notes").insertOne(new Document("jobCardId", jobId).append("technicianId", 1001L)
                .append("note", "Front pads were below the safe service limit. Discs remain within specification.")
                .append("category", "INSPECTION").append("privateNote", false).append("createdAt", date(now.minus(10, ChronoUnit.DAYS))));
        mongo.getCollection("service_history_logs").insertOne(new Document("vehicleId", 1003L).append("bookingId", 1003L)
                .append("serviceDate", date(now.minus(9, ChronoUnit.DAYS))).append("summary", "Front brake service completed")
                .append("services", List.of("Brake inspection", "Front pad replacement", "Road test"))
                .append("partsUsed", List.of("PAD-FR-HON x 1")).append("odometer", 35900L)
                .append("nextServiceDue", date(now.plus(171, ChronoUnit.DAYS))).append("createdAt", date(now.minus(9, ChronoUnit.DAYS))));
        mongo.getCollection("complaints_feedback").insertOne(new Document("customerId", 1003L).append("vehicleId", 1003L).append("bookingId", 1003L)
                .append("type", "FEEDBACK").append("subject", "Brake service experience")
                .append("message", "Clear explanation and the vehicle was delivered on time.").append("rating", 5)
                .append("status", "CLOSED").append("resolution", "Thanked customer for the feedback.")
                .append("createdAt", date(now.minus(8, ChronoUnit.DAYS))).append("updatedAt", date(now.minus(8, ChronoUnit.DAYS))));
        mongo.getCollection("diagnostic_summaries").insertOne(new Document("vehicleId", 1003L).append("bookingId", 1003L).append("jobCardId", jobId)
                .append("scanDate", date(now.minus(10, ChronoUnit.DAYS))).append("odometer", 35900L)
                .append("diagnosticCodes", List.of()).append("observations", List.of("No active powertrain codes", "Front brake pads below service limit"))
                .append("recommendedActions", List.of("Replace front brake pads", "Reinspect at next service"))
                .append("healthStatus", "GOOD").append("createdAt", date(now.minus(10, ChronoUnit.DAYS))));
    }

    private Date date(Instant instant) { return Date.from(instant); }
}
