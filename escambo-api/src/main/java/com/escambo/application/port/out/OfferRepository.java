package com.escambo.application.port.out;

import com.escambo.domain.offer.Offer;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;

import java.util.List;
import java.util.Optional;

public interface OfferRepository {

    Optional<Offer> findById(String id);

    Offer save(Offer offer);

    /** Ofertas ativas, filtradas por categoria, bairro e texto (todos opcionais). */
    PageResult<Offer> searchActive(OfferFilter filter, PageQuery pageQuery);

    List<Offer> findByOwner(String ownerId);

    record OfferFilter(String categoryCode, String neighborhood, String text) {
    }
}
