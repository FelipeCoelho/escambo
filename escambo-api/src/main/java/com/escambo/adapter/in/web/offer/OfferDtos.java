package com.escambo.adapter.in.web.offer;

import com.escambo.adapter.in.web.MemberNames;
import com.escambo.domain.offer.Category;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.offer.OfferType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.time.Instant;

public final class OfferDtos {

    private OfferDtos() {
    }

    public record CategoryResponse(String code, String name, String icon) {

        static CategoryResponse from(Category category) {
            return new CategoryResponse(category.code(), category.name(), category.icon());
        }
    }

    public record OfferRequest(@NotNull OfferType type, @NotBlank @Size(max = 80) String title,
                               @NotBlank @Size(max = 1000) String description,
                               @NotBlank @Size(max = 20) String categoryCode,
                               @NotNull @DecimalMin("0.01") @Digits(integer = 6, fraction = 2) BigDecimal price,
                               @URL @Size(max = 500) String photoUrl, boolean active) {
    }

    public record SellerSummary(String id, String name, double averageRating, int reviewCount) {
    }

    public record OfferResponse(String id, OfferType type, String title, String description, String categoryCode,
                                BigDecimal price, String photoUrl, String neighborhood, boolean active,
                                SellerSummary seller, Instant createdAt) {

        static OfferResponse from(Offer offer, MemberNames.Lookup names) {
            var seller = names.of(offer.ownerId());
            return new OfferResponse(offer.id(), offer.type(), offer.title(), offer.description(),
                    offer.categoryCode(), offer.price().amount(), offer.photoUrl(), offer.neighborhood(),
                    offer.active(), new SellerSummary(offer.ownerId(), seller.name(), seller.averageRating(),
                    seller.reviewCount()), offer.createdAt());
        }
    }
}
