package com.escambo.adapter.out.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

interface ReviewMongoRepository extends MongoRepository<ReviewDocument, String> {

    boolean existsByTradeIdAndAuthorId(String tradeId, String authorId);

    List<ReviewDocument> findByTargetId(String targetId);

    List<ReviewDocument> findByTradeId(String tradeId);
}
