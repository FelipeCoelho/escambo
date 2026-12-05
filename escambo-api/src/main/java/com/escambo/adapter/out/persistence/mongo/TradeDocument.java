package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;

@Document("trades")
@CompoundIndexes({
        @CompoundIndex(name = "buyer_status", def = "{'buyerId': 1, 'status': 1}"),
        @CompoundIndex(name = "seller_created", def = "{'sellerId': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "status_delivered", def = "{'status': 1, 'deliveredAt': 1}")
})
record TradeDocument(@Id String id, String offerId, String offerTitle, String buyerId, String sellerId,
                     @Field(targetType = FieldType.DECIMAL128) BigDecimal price, TradeStatus status,
                     Instant deliveredAt, boolean buyerRequestedCancel, boolean sellerRequestedCancel,
                     String disputeReason, String disputeOpenedBy, Instant createdAt, Instant closedAt,
                     @Version Long version) {

    TradeDocument withVersion(Long newVersion) {
        return new TradeDocument(id, offerId, offerTitle, buyerId, sellerId, price, status, deliveredAt,
                buyerRequestedCancel, sellerRequestedCancel, disputeReason, disputeOpenedBy, createdAt, closedAt,
                newVersion);
    }

    static TradeDocument from(Trade trade) {
        return new TradeDocument(trade.id(), trade.offerId(), trade.offerTitle(), trade.buyerId(), trade.sellerId(),
                trade.price().amount(), trade.status(), trade.deliveredAt(), trade.buyerRequestedCancel(),
                trade.sellerRequestedCancel(), trade.disputeReason(), trade.disputeOpenedBy(), trade.createdAt(),
                trade.closedAt(), trade.version());
    }

    Trade toDomain() {
        return new Trade(id, offerId, offerTitle, buyerId, sellerId, new Cu(price), status, deliveredAt,
                buyerRequestedCancel, sellerRequestedCancel, disputeReason, disputeOpenedBy, createdAt, closedAt,
                version);
    }
}
