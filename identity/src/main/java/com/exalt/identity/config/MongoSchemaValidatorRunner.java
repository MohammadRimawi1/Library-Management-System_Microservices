package com.exalt.identity.config;

import com.exalt.identity.models.users.Role;
import com.exalt.identity.models.users.User;
import com.exalt.identity.repositories.UserRepository;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Applies MongoDB $jsonSchema validation, indexes, and initial admin seeding
 * for the Identity Service at application startup.
 * @author Mohammad Rimawi
 */
@Component
public class MongoSchemaValidatorRunner implements CommandLineRunner {
    private final MongoTemplate mongoTemplate;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${identity.admin-email}")
    private String adminEmail;

    @Value("${identity.admin-password}")
    private String adminPassword;

    public MongoSchemaValidatorRunner(MongoTemplate mongoTemplate,
                                      UserRepository userRepository,
                                      PasswordEncoder passwordEncoder) {
        this.mongoTemplate = mongoTemplate;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        applyBorrowerValidation();
        applyUserIndexes();
        seedAdminAccount();
    }

    /**
     * Applies schema validation rules to the borrowers collection
     */
    private void applyBorrowerValidation() {
        MongoDatabase db = mongoTemplate.getDb();

        Document schema = new Document("$jsonSchema", new Document()
                .append("bsonType", "object")
                .append("required", List.of("name"))
                .append("properties", new Document()
                        .append("name", new Document()
                                .append("bsonType", "string")
                                .append("minLength", 2)
                                .append("maxLength", 100)
                                .append("description", "must be a string between 2 and 100 characters"))
                )
        );

        applyValidator(db, "borrowers", schema);
    }

    /**
     * Ensures a unique index on User.email to reject concurrent duplicate registrations at DB level
     */
    private void applyUserIndexes() {
        mongoTemplate.indexOps(User.class)
                .createIndex(new Index().on("email", Sort.Direction.ASC).unique());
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

    /**
     * Seeds the single initial admin account at startup if none exists in the database.
     */
    private void seedAdminAccount() {
        boolean adminExists = userRepository.existsByRole(Role.ADMIN);
        if (!adminExists) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}