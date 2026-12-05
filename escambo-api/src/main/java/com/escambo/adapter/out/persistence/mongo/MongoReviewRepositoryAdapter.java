package com.escambo.adapter.out.persistence.mongo;

import com.escambo.application.port.out.ReviewRepository;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.trade.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoReviewRepositoryAdapter implements ReviewRepository {

    private final ReviewMongoRepository repository;

    @Override
    public Review save(Review review) {
        try {
            return repository.insert(ReviewDocument.from(review)).toDomain();
        } catch (DuplicateKeyException alreadyReviewed) {
            throw new ConflictException("Você já avaliou esta troca");
        }
    }

    @Override
    public boolean existsByTradeAndAuthor(String tradeId, String authorId) {
        return repository.existsByTradeIdAndAuthorId(tradeId, authorId);
    }

    @Override
    public List<Review> findByTarget(String targetId) {
        return repository.findByTargetId(targetId).stream().map(ReviewDocument::toDomain).toList();
    }

    @Override
    public List<Review> findByTrade(String tradeId) {
        return repository.findByTradeId(tradeId).stream().map(ReviewDocument::toDomain).toList();
    }
}
