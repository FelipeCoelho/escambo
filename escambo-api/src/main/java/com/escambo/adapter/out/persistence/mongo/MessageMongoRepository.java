package com.escambo.adapter.out.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

interface MessageMongoRepository extends MongoRepository<MessageDocument, String> {

    List<MessageDocument> findByTradeIdOrderBySentAtAsc(String tradeId);
}
