package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.trade.TradeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

interface TradeMongoRepository extends MongoRepository<TradeDocument, String> {

    @Query("{ '$or': [ { 'buyerId': ?0 }, { 'sellerId': ?0 } ] }")
    Page<TradeDocument> findByParticipant(String memberId, Pageable pageable);

    List<TradeDocument> findByBuyerIdAndStatusIn(String buyerId, Collection<TradeStatus> statuses);

    List<TradeDocument> findByStatusAndDeliveredAtLessThanEqual(TradeStatus status, Instant deliveredUntil);

    Page<TradeDocument> findByStatus(TradeStatus status, Pageable pageable);

    long countByStatus(TradeStatus status);
}
