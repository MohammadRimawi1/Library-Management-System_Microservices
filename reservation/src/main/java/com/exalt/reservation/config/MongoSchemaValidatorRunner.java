package com.exalt.reservation.config;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Applies MongoDB $jsonSchema validation for the Reservation Service's own collection
 * (reservations) at application startup - this is enforced by the database itself.
 * @author Mohammad Rimawi
 */
@Component
public class MongoSchemaValidatorRunner implements CommandLineRunner {
    private final MongoTemplate mongoTemplate;

    public MongoSchemaValidatorRunner(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) {
        applyReservationValidation();
    }

    /**
     * Applies schema validation rules to the reservations collection
     */
    private void applyReservationValidation() {
        MongoDatabase db = mongoTemplate.getDb();

        Document schema = new Document("$jsonSchema", new Document()
                .append("bsonType", "object")
                .append("required", List.of("status"))
                .append("properties", new Document()
                        .append("status", new Document()
                                .append("bsonType", "string")
                                .append("enum", List.of("PENDING", "ACTIVE", "RETURNED", "EXPIRED"))
                                .append("description", "must be one of the defined reservation statuses"))
                )
        );

        applyValidator(db, "reservations", schema);
    }

    /**
     * Applies a $jsonSchema validator to the given collection.
     * Ensures the collection exists first to prevent NamespaceNotFound errors.
     */
    private void applyValidator(MongoDatabase db, String collectionName, Document schema) {
        if (!mongoTemplate.collectionExists(collectionName)) {
            mongoTemplate.createCollection(collectionName);
        }

        Document command = new Document("collMod", collectionName)
                .append("validator", schema)
                .append("validationLevel", "strict")
                .append("validationAction", "error");

        db.runCommand(command);
    }
}