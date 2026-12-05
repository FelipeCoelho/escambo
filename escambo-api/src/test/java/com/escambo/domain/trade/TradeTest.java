package com.escambo.domain.trade;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.offer.OfferType;
import com.escambo.domain.shared.BusinessRuleException;
import com.escambo.domain.shared.ForbiddenOperationException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TradeTest {

    private static final Instant NOW = Instant.parse("2026-12-05T12:00:00Z");
    private static final Duration WEEK = Duration.ofDays(7);

    private static Trade reserved() {
        var offer = Offer.publish("joao", OfferType.SERVICO, "Conserto", "Vazamento", "REPAROS", Cu.of(32), null,
                "Centro", NOW);
        return Trade.reserve(offer, "maria", NOW);
    }

    @Test
    void contratarReservaComPrecoCopiadoDaOferta() {
        var trade = reserved();

        assertThat(trade.status()).isEqualTo(TradeStatus.RESERVADA);
        assertThat(trade.price()).isEqualTo(Cu.of(32));
        assertThat(trade.holdsCoins()).isTrue();
    }

    @Test
    void naoContrataAPropriaOfertaNemOfertaInativa() {
        var offer = Offer.publish("joao", OfferType.SERVICO, "Conserto", "x", "REPAROS", Cu.of(32), null, "C", NOW);

        assertThatThrownBy(() -> Trade.reserve(offer, "joao", NOW)).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> Trade.reserve(offer.withActive(false, NOW), "maria", NOW))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void soOCompradorConfirmaESoOVendedorEntrega() {
        var trade = reserved();

        assertThatThrownBy(() -> trade.markDelivered("maria", NOW)).isInstanceOf(ForbiddenOperationException.class);
        assertThatThrownBy(() -> trade.confirm("joao", NOW)).isInstanceOf(ForbiddenOperationException.class);

        trade.confirm("maria", NOW);
        assertThat(trade.status()).isEqualTo(TradeStatus.CONCLUIDA);
        assertThat(trade.holdsCoins()).isFalse();
    }

    @Test
    void confirmacaoAutomaticaSoDepoisDe7DiasDaEntrega() {
        var trade = reserved();
        assertThat(trade.autoConfirmIfExpired(NOW.plus(Duration.ofDays(30)), WEEK)).isFalse();

        trade.markDelivered("joao", NOW);
        assertThat(trade.autoConfirmIfExpired(NOW.plus(Duration.ofDays(6)), WEEK)).isFalse();
        assertThat(trade.autoConfirmIfExpired(NOW.plus(WEEK), WEEK)).isTrue();
        assertThat(trade.status()).isEqualTo(TradeStatus.CONCLUIDA);
    }

    @Test
    void cancelamentoExigeAsDuasPartes() {
        var trade = reserved();

        trade.requestCancel("maria", NOW);
        assertThat(trade.status()).isEqualTo(TradeStatus.RESERVADA);

        trade.requestCancel("joao", NOW);
        assertThat(trade.status()).isEqualTo(TradeStatus.CANCELADA);
    }

    @Test
    void disputaMantemOsCoinsBloqueadosAteADecisao() {
        var trade = reserved();
        trade.openDispute("maria", "Serviço não foi feito");

        assertThat(trade.status()).isEqualTo(TradeStatus.EM_DISPUTA);
        assertThat(trade.holdsCoins()).isTrue();
        assertThatThrownBy(() -> trade.confirm("maria", NOW)).isInstanceOf(BusinessRuleException.class);

        trade.resolveDispute(DisputeDecision.FAVOR_COMPRADOR, NOW);
        assertThat(trade.status()).isEqualTo(TradeStatus.CANCELADA);
    }

    @Test
    void avaliacaoSoEmTrocaConcluidaENuncaAutoavaliacao() {
        var trade = reserved();
        assertThatThrownBy(() -> Review.of(trade, "maria", 5, "", NOW)).isInstanceOf(BusinessRuleException.class);

        trade.confirm("maria", NOW);
        assertThat(Review.of(trade, "maria", 5, "", NOW).targetId()).isEqualTo("joao");
        assertThatThrownBy(() -> Review.of(trade, "maria", 6, "", NOW)).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> Review.of(trade, "ana", 5, "", NOW)).isInstanceOf(ForbiddenOperationException.class);
    }
}
