package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.application.port.out.ReviewRepository;
import com.escambo.domain.trade.Review;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@Profile("inmemory")
public class InMemoryReviewRepository implements ReviewRepository {

    private final List<Review> reviews = new CopyOnWriteArrayList<>();

    @Override
    public Review save(Review review) {
        reviews.add(review);
        return review;
    }

    @Override
    public boolean existsByTradeAndAuthor(String tradeId, String authorId) {
        return reviews.stream().anyMatch(review -> review.tradeId().equals(tradeId)
                && review.authorId().equals(authorId));
    }

    @Override
    public List<Review> findByTarget(String targetId) {
        return reviews.stream().filter(review -> review.targetId().equals(targetId)).toList();
    }

    @Override
    public List<Review> findByTrade(String tradeId) {
        return reviews.stream().filter(review -> review.tradeId().equals(tradeId)).toList();
    }
}
