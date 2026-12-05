package com.escambo.adapter.out.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

interface MemberMongoRepository extends MongoRepository<MemberDocument, String> {

    Optional<MemberDocument> findByEmail(String email);
}
