package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.trade.Review;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("reviews")
@CompoundIndex(name = "uma_avaliacao_por_parte", def = "{'tradeId': 1, 'authorId': 1}", unique = true)
record ReviewDocument(@Id String id, String tradeId, String authorId, @Indexed String targetId, int rating,
                      String comment, Instant createdAt) {

    static ReviewDocument from(Review review) {
        return new ReviewDocument(review.id(), review.tradeId(), review.authorId(), review.targetId(),
                review.rating(), review.comment(), review.createdAt());
    }

    Review toDomain() {
        return new Review(id, tradeId, authorId, targetId, rating, comment, createdAt);
    }
}
