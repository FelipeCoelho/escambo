package com.escambo.adapter.out.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

interface OfferMongoRepository extends MongoRepository<OfferDocument, String> {

    List<OfferDocument> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
}
