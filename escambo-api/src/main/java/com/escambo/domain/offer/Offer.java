package com.escambo.domain.offer;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.shared.Guards;
import com.escambo.domain.shared.Ids;

import java.time.Instant;

/**
 * Oferta da vitrine com preço livre em CU (regra 2). O bairro é copiado do
 * perfil do dono para permitir a busca por bairro.
 */
public record Offer(
        String id,
        String ownerId,
        OfferType type,
        String title,
        String description,
        String categoryCode,
        Cu price,
        String photoUrl,
        String neighborhood,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {

    public Offer {
        title = Guards.requireText(title, 80, "Título");
        description = Guards.requireText(description, 1000, "Descrição");
        categoryCode = Categories.require(categoryCode).code();
        Guards.requireThat(price.isPositive(), "O preço deve ser maior que zero");
    }

    public static Offer publish(String ownerId, OfferType type, String title, String description,
                                String categoryCode, Cu price, String photoUrl, String neighborhood, Instant now) {
        return new Offer(Ids.newId(), ownerId, type, title, description, categoryCode, price, photoUrl,
                neighborhood, true, now, now);
    }

    public Offer withContent(OfferType newType, String newTitle, String newDescription, String newCategoryCode,
                             Cu newPrice, String newPhotoUrl, String newNeighborhood, boolean newActive,
                             Instant now) {
        return new Offer(id, ownerId, newType, newTitle, newDescription, newCategoryCode, newPrice, newPhotoUrl,
                newNeighborhood, newActive, createdAt, now);
    }

    public Offer withActive(boolean newActive, Instant now) {
        return new Offer(id, ownerId, type, title, description, categoryCode, price, photoUrl, neighborhood,
                newActive, createdAt, now);
    }
}
