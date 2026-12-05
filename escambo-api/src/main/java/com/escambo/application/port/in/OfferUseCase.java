package com.escambo.application.port.in;

import com.escambo.application.port.out.OfferRepository.OfferFilter;
import com.escambo.domain.offer.Category;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.offer.OfferType;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;

import java.math.BigDecimal;
import java.util.List;

public interface OfferUseCase {

    List<Category> categories();

    PageResult<Offer> search(OfferFilter filter, PageQuery pageQuery);

    Offer get(String offerId);

    List<Offer> mine(String ownerId);

    Offer publish(String ownerId, OfferCommand command);

    Offer update(String ownerId, String offerId, OfferCommand command);

    record OfferCommand(OfferType type, String title, String description, String categoryCode, BigDecimal price,
                        String photoUrl, boolean active) {
    }
}
