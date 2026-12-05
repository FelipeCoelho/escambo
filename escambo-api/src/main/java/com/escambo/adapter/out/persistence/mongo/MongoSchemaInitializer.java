package com.escambo.adapter.out.persistence.mongo;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.CollectionOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.schema.JsonSchemaProperty;
import org.springframework.data.mongodb.core.schema.MongoJsonSchema;
import org.springframework.data.mongodb.core.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/** $jsonSchema formaliza os campos que o código já exige — documento malformado é rejeitado. */
@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoSchemaInitializer implements ApplicationRunner {

    private final MongoTemplate mongoTemplate;

    @Override
    public void run(ApplicationArguments args) {
        schemas().forEach(this::applySchema);
    }

    private void applySchema(String collection, MongoJsonSchema schema) {
        Optional.of(collection)
                .filter(mongoTemplate::collectionExists)
                .ifPresentOrElse(
                        existing -> mongoTemplate.executeCommand(new Document("collMod", existing)
                                .append("validator", schema.toDocument())
                                .append("validationLevel", "strict")),
                        () -> mongoTemplate.createCollection(collection,
                                CollectionOptions.empty().validator(Validator.schema(schema))));
    }

    private static Map<String, MongoJsonSchema> schemas() {
        return Map.of(
                "ledger_entries", MongoJsonSchema.builder()
                        .required("accountId", "tradeId", "amount", "createdAt")
                        .properties(JsonSchemaProperty.string("accountId"), JsonSchemaProperty.string("tradeId"),
                                JsonSchemaProperty.decimal128("amount"), JsonSchemaProperty.date("createdAt"))
                        .build(),
                "trades", MongoJsonSchema.builder()
                        .required("offerId", "buyerId", "sellerId", "price", "status", "createdAt")
                        .properties(JsonSchemaProperty.decimal128("price"), JsonSchemaProperty.string("status"))
                        .build(),
                "members", MongoJsonSchema.builder()
                        .required("email", "passwordHash", "name", "neighborhood", "role", "status")
                        .build(),
                "offers", MongoJsonSchema.builder()
                        .required("ownerId", "title", "categoryCode", "price", "active")
                        .properties(JsonSchemaProperty.decimal128("price"))
                        .build());
    }
}
