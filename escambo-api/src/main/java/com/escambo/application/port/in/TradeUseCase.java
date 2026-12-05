package com.escambo.application.port.in;

import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.trade.Message;
import com.escambo.domain.trade.Review;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;

import java.time.Instant;
import java.util.List;

public interface TradeUseCase {

    Trade contract(String buyerId, String offerId);

    TradeDetails get(String memberId, String tradeId);

    PageResult<Trade> mine(String memberId, PageQuery pageQuery);

    Trade markDelivered(String sellerId, String tradeId);

    Trade confirm(String buyerId, String tradeId);

    Trade requestCancel(String memberId, String tradeId);

    Trade openDispute(String memberId, String tradeId, String reason);

    Review review(String memberId, String tradeId, int rating, String comment);

    List<Message> messages(String memberId, String tradeId);

    Message sendMessage(String memberId, String tradeId, String text);

    /** Confirma automaticamente as trocas vencidas e devolve quantas foram liquidadas. */
    int autoConfirmExpired(Instant now);

    record TradeDetails(Trade trade, List<Review> reviews) {

        public boolean reviewPendingFor(String memberId) {
            return trade.status() == TradeStatus.CONCLUIDA
                    && reviews.stream().noneMatch(review -> review.authorId().equals(memberId));
        }
    }
}
