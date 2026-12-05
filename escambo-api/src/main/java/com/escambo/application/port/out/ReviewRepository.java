package com.escambo.application.port.out;

import com.escambo.domain.trade.Review;

import java.util.List;

public interface ReviewRepository {

    Review save(Review review);

    boolean existsByTradeAndAuthor(String tradeId, String authorId);

    List<Review> findByTarget(String targetId);

    List<Review> findByTrade(String tradeId);
}
