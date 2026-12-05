package com.escambo.domain.trade;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.shared.Guards;
import com.escambo.domain.shared.Ids;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * Agregado da troca. O preço é copiado da oferta no aceite e nunca mais muda
 * (RN03). Sem setters: o estado só muda pelas transições abaixo.
 */
@Getter
@Accessors(fluent = true)
public final class Trade {

    private final String id;
    private final String offerId;
    private final String offerTitle;
    private final String buyerId;
    private final String sellerId;
    private final Cu price;
    private final Instant createdAt;
    private final Long version;
    private TradeStatus status;
    private Instant deliveredAt;
    private boolean buyerRequestedCancel;
    private boolean sellerRequestedCancel;
    private String disputeReason;
    private String disputeOpenedBy;
    private Instant closedAt;

    @SuppressWarnings("java:S107")
    public Trade(String id, String offerId, String offerTitle, String buyerId, String sellerId, Cu price,
                 TradeStatus status, Instant deliveredAt, boolean buyerRequestedCancel,
                 boolean sellerRequestedCancel, String disputeReason, String disputeOpenedBy, Instant createdAt,
                 Instant closedAt, Long version) {
        this.id = id;
        this.offerId = offerId;
        this.offerTitle = offerTitle;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.price = price;
        this.status = status;
        this.deliveredAt = deliveredAt;
        this.buyerRequestedCancel = buyerRequestedCancel;
        this.sellerRequestedCancel = sellerRequestedCancel;
        this.disputeReason = disputeReason;
        this.disputeOpenedBy = disputeOpenedBy;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.version = version;
    }

    /** Contratar: os CU ficam reservados até a confirmação (regra 5). */
    public static Trade reserve(Offer offer, String buyerId, Instant now) {
        Guards.requireThat(offer.active(), "Oferta indisponível");
        Guards.requireThat(!offer.ownerId().equals(buyerId), "Não é possível contratar a própria oferta");
        return new Trade(Ids.newId(), offer.id(), offer.title(), buyerId, offer.ownerId(), offer.price(),
                TradeStatus.RESERVADA, null, false, false, null, null, now, null, null);
    }

    /** Vendedor marca "concluído": inicia o prazo de confirmação automática. */
    public void markDelivered(String actorId, Instant now) {
        Guards.requireAllowed(sellerId.equals(actorId), "Apenas quem vendeu marca a entrega");
        requireStatus(EnumSet.of(TradeStatus.RESERVADA));
        Guards.requireThat(deliveredAt == null, "Entrega já registrada");
        deliveredAt = now;
    }

    /** Comprador confirma a entrega — a liquidação acontece em seguida. */
    public void confirm(String actorId, Instant now) {
        Guards.requireAllowed(buyerId.equals(actorId), "Apenas quem comprou confirma a entrega");
        requireStatus(EnumSet.of(TradeStatus.RESERVADA));
        close(TradeStatus.CONCLUIDA, now);
    }

    /** Regra 6: sem resposta do comprador em N dias após a entrega, a troca é confirmada. */
    public boolean autoConfirmIfExpired(Instant now, Duration window) {
        var expired = status == TradeStatus.RESERVADA
                && Optional.ofNullable(deliveredAt).map(delivered -> !delivered.plus(window).isAfter(now)).orElse(false);
        Optional.of(expired).filter(Boolean::booleanValue).ifPresent(yes -> close(TradeStatus.CONCLUIDA, now));
        return expired;
    }

    /** Cancelamento exige o pedido das duas partes (diagrama da seção 8). */
    public void requestCancel(String actorId, Instant now) {
        requireParticipant(actorId);
        requireStatus(EnumSet.of(TradeStatus.RESERVADA));
        buyerRequestedCancel = buyerRequestedCancel || buyerId.equals(actorId);
        sellerRequestedCancel = sellerRequestedCancel || sellerId.equals(actorId);
        Optional.of(buyerRequestedCancel && sellerRequestedCancel).filter(Boolean::booleanValue)
                .ifPresent(both -> close(TradeStatus.CANCELADA, now));
    }

    /** RN09: problema na troca segue para mediação de um administrador. */
    public void openDispute(String actorId, String reason) {
        requireParticipant(actorId);
        requireStatus(EnumSet.of(TradeStatus.RESERVADA));
        disputeReason = Guards.requireText(reason, 1000, "Motivo");
        disputeOpenedBy = actorId;
        status = TradeStatus.EM_DISPUTA;
    }

    public void resolveDispute(DisputeDecision decision, Instant now) {
        requireStatus(EnumSet.of(TradeStatus.EM_DISPUTA));
        close(decision == DisputeDecision.FAVOR_VENDEDOR ? TradeStatus.CONCLUIDA : TradeStatus.CANCELADA, now);
    }

    public boolean isParticipant(String memberId) {
        return buyerId.equals(memberId) || sellerId.equals(memberId);
    }

    public String counterpartOf(String memberId) {
        return buyerId.equals(memberId) ? sellerId : buyerId;
    }

    public boolean holdsCoins() {
        return TradeStatus.HOLDS_COINS.contains(status);
    }

    private void close(TradeStatus finalStatus, Instant now) {
        status = finalStatus;
        closedAt = now;
    }

    private void requireParticipant(String actorId) {
        Guards.requireAllowed(isParticipant(actorId), "Apenas as partes da troca podem fazer isso");
    }

    private void requireStatus(Set<TradeStatus> allowed) {
        Guards.requireThat(allowed.contains(status), "Ação não permitida no status atual: " + status);
    }
}
