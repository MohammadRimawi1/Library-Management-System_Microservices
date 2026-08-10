package com.exalt.catalog.config;

import com.exalt.catalog.models.libraryitems.LibraryItem;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Collation;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Applies MongoDB $jsonSchema validation and indexes for this service's own collection
 * (library_items) at application startup - this is enforced by the database itself.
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
        applyLibraryItemValidation();
        applyLibraryItemIndexes();
    }

    /**
     * A method for applying the LibraryItem validation on the schema level
     */
    private void applyLibraryItemValidation() {
        MongoDatabase db = mongoTemplate.getDb();

        Document schema = new Document("$jsonSchema", new Document()
                .append("bsonType", "object")
                .append("required", List.of("title", "language"))
                .append("properties", new Document()
                        .append("title", new Document()
                                .append("bsonType", "string")
                                .append("minLength", 2)
                                .append("maxLength", 150)
                                .append("description", "must be a string between 2 and 150 characters"))
                        .append("language", new Document()
                                .append("bsonType", "string")
                                .append("minLength", 2)
                                .append("maxLength", 50)
                                .append("description", "must be a string between 2 and 50 characters"))
                        .append("description", new Document()
                                .append("bsonType", "string")
                                .append("maxLength", 2000)
                                .append("description", "must not exceed 2000 characters"))
                )
        );

        applyValidator(db, "library_items", schema);
    }

    /**
     * A method for ensuring a unique compound index on title + edition + author.name,
     * so the database itself rejects a concurrent duplicate item creation instead of
     * relying only on the app-level check in LibraryItemServices
     */
    private void applyLibraryItemIndexes() {
        mongoTemplate.indexOps(LibraryItem.class)
                .createIndex(new Index()
                        .on("title", Sort.Direction.ASC)
                        .on("edition", Sort.Direction.ASC)
                        .on("author.name", Sort.Direction.ASC)
                        .unique()
                        .collation(Collation.of("en").strength(Collation.ComparisonLevel.secondary())));
    }

    private void applyValidator(MongoDatabase db, String collectionName, Document schema) {
        // Ensure the collection is created before trying to modify its schema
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