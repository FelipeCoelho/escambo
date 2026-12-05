package com.escambo.adapter.in.web.trade;

import com.escambo.adapter.in.web.MemberNames;
import com.escambo.application.port.in.TradeUseCase.TradeDetails;
import com.escambo.domain.trade.Message;
import com.escambo.domain.trade.Review;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class TradeDtos {

    private TradeDtos() {
    }

    public record ContractRequest(@NotBlank String offerId) {
    }

    public record DisputeRequest(@NotBlank @Size(max = 1000) String reason) {
    }

    public record ReviewRequest(@Min(1) @Max(5) int rating, @Size(max = 500) String comment) {
    }

    public record MessageRequest(@NotBlank @Size(max = 1000) String text) {
    }

    public record ReviewResponse(String authorId, String authorName, int rating, String comment, Instant createdAt) {

        static ReviewResponse from(Review review, MemberNames.Lookup names) {
            return new ReviewResponse(review.authorId(), names.of(review.authorId()).name(), review.rating(),
                    review.comment(), review.createdAt());
        }
    }

    public record MessageResponse(String id, String senderId, String senderName, boolean mine, String text,
                                  Instant sentAt) {

        static MessageResponse from(Message message, String viewerId, MemberNames.Lookup names) {
            return new MessageResponse(message.id(), message.senderId(), names.of(message.senderId()).name(),
                    message.senderId().equals(viewerId), message.text(), message.sentAt());
        }
    }

    public record TradeResponse(String id, String offerId, String offerTitle, BigDecimal price, TradeStatus status,
                                String myRole, String counterpartId, String counterpartName, Instant createdAt,
                                Instant deliveredAt, Instant autoConfirmAt, boolean buyerRequestedCancel,
                                boolean sellerRequestedCancel, String disputeReason, Instant closedAt,
                                boolean reviewPending, List<ReviewResponse> reviews) {

        static TradeResponse from(TradeDetails details, String viewerId, Duration autoConfirmWindow,
                                  MemberNames.Lookup names) {
            var trade = details.trade();
            var counterpartId = trade.counterpartOf(viewerId);
            return new TradeResponse(trade.id(), trade.offerId(), trade.offerTitle(), trade.price().amount(),
                    trade.status(), trade.buyerId().equals(viewerId) ? "COMPRADOR" : "VENDEDOR", counterpartId,
                    names.of(counterpartId).name(), trade.createdAt(), trade.deliveredAt(),
                    autoConfirmAt(trade, autoConfirmWindow), trade.buyerRequestedCancel(),
                    trade.sellerRequestedCancel(), trade.disputeReason(), trade.closedAt(),
                    details.reviewPendingFor(viewerId),
                    details.reviews().stream().map(review -> ReviewResponse.from(review, names)).toList());
        }

        /** Data em que a troca será confirmada sozinha, se o comprador não responder (regra 6). */
        private static Instant autoConfirmAt(Trade trade, Duration autoConfirmWindow) {
            return Optional.ofNullable(trade.deliveredAt())
                    .filter(delivered -> trade.status() == TradeStatus.RESERVADA)
                    .map(delivered -> delivered.plus(autoConfirmWindow))
                    .orElse(null);
        }
    }
}
