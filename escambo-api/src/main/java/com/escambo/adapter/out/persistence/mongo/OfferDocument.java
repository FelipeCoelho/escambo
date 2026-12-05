package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.offer.OfferType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;

@Document("offers")
@CompoundIndex(name = "vitrine", def = "{'active': 1, 'categoryCode': 1, 'neighborhood': 1, 'createdAt': -1}")
record OfferDocument(@Id String id, @Indexed String ownerId, OfferType type, String title, String description,
                     String categoryCode, @Field(targetType = FieldType.DECIMAL128) BigDecimal price,
                     String photoUrl, String neighborhood, boolean active, Instant createdAt, Instant updatedAt) {

    static OfferDocument from(Offer offer) {
        return new OfferDocument(offer.id(), offer.ownerId(), offer.type(), offer.title(), offer.description(),
                offer.categoryCode(), offer.price().amount(), offer.photoUrl(), offer.neighborhood(), offer.active(),
                offer.createdAt(), offer.updatedAt());
    }

    Offer toDomain() {
        return new Offer(id, ownerId, type, title, description, categoryCode, new Cu(price), photoUrl, neighborhood,
                active, createdAt, updatedAt);
    }
}
