package com.escambo.application;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.member.MemberStatus;
import com.escambo.domain.shared.BusinessRuleException;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.shared.ForbiddenOperationException;
import com.escambo.domain.shared.ResourceNotFoundException;
import com.escambo.domain.trade.DisputeDecision;
import com.escambo.domain.trade.TradeStatus;
import com.escambo.support.TestNetwork;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TradeServiceTest {

    private final TestNetwork network = new TestNetwork();
    private final String joao = network.member("Joao");
    private final String maria = network.member("Maria");
    private final String ana = network.member("Ana");

    @Test
    void exemploDoDocumentoCirculacaoDeCoins() {
        network.completedTrade(maria, joao, "32", 5);
        var bolo = network.trades.contract(joao, network.offer(ana, "15"));

        var walletJoao = network.wallets.wallet(joao);
        assertThat(walletJoao.balance()).isEqualTo(Cu.of(32));
        assertThat(walletJoao.reserved()).isEqualTo(Cu.of(15));
        assertThat(walletJoao.available()).isEqualTo(Cu.of(17));
        assertThat(network.wallets.wallet(maria).balance()).isEqualTo(Cu.of(-32));

        network.trades.markDelivered(ana, bolo.id());
        network.trades.confirm(joao, bolo.id());
        assertThat(network.wallets.wallet(ana).balance()).isEqualTo(Cu.of(15));
        assertThat(network.ledger.totalSum()).isEqualTo(Cu.ZERO);
    }

    @Test
    void naoPermiteUltrapassarOLimiteDeMenos50() {
        network.trades.contract(maria, network.offer(joao, "40"));

        assertThatThrownBy(() -> network.trades.contract(maria, network.offer(joao, "10.01")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("limite");
        assertThat(network.trades.contract(maria, network.offer(joao, "10")).status())
                .isEqualTo(TradeStatus.RESERVADA);
    }

    @Test
    void limiteSobeDepoisDe5TrocasBemAvaliadas() {
        assertThat(network.wallets.wallet(joao).creditLimit()).isEqualTo(Cu.of(50));
        java.util.stream.IntStream.range(0, 5).forEach(i -> network.completedTrade(maria, joao, "1", 5));

        assertThat(network.wallets.wallet(joao).creditLimit()).isEqualTo(Cu.of(100));
        assertThat(network.wallets.wallet(maria).creditLimit()).isEqualTo(Cu.of(100));
    }

    @Test
    void avaliacoesRuinsNaoAumentamOLimite() {
        java.util.stream.IntStream.range(0, 5).forEach(i -> network.completedTrade(maria, joao, "1", 3));

        assertThat(network.wallets.wallet(joao).creditLimit()).isEqualTo(Cu.of(50));
    }

    @Test
    void mesmaTrocaNaoELiquidadaDuasVezes() {
        var trade = network.trades.contract(maria, network.offer(joao, "20"));
        network.trades.confirm(maria, trade.id());

        assertThatThrownBy(() -> network.trades.confirm(maria, trade.id())).isInstanceOf(BusinessRuleException.class);
        var replay = com.escambo.domain.coin.LedgerEntry.settlement(trade.id(), maria, joao, Cu.of(20), "replay",
                network.clock.instant());
        assertThatThrownBy(() -> network.ledger.append(replay)).isInstanceOf(ConflictException.class);
        assertThat(network.ledger.countEntries()).isEqualTo(2);
    }

    @Test
    void confirmacaoAutomaticaLiquidaDepoisDe7Dias() {
        var trade = network.trades.contract(maria, network.offer(joao, "20"));
        network.trades.markDelivered(joao, trade.id());

        network.clock.advance(Duration.ofDays(6));
        assertThat(network.trades.autoConfirmExpired(network.clock.instant())).isZero();

        network.clock.advance(Duration.ofDays(1));
        assertThat(network.trades.autoConfirmExpired(network.clock.instant())).isEqualTo(1);
        assertThat(network.wallets.wallet(joao).balance()).isEqualTo(Cu.of(20));
    }

    @Test
    void cancelamentoBilateralLiberaAReserva() {
        var trade = network.trades.contract(maria, network.offer(joao, "30"));
        network.trades.requestCancel(maria, trade.id());
        network.trades.requestCancel(joao, trade.id());

        assertThat(network.wallets.wallet(maria).reserved()).isEqualTo(Cu.ZERO);
        assertThat(network.ledger.countEntries()).isZero();
    }

    @Test
    void disputaResolvidaAFavorDoVendedorLiquida() {
        var trade = network.trades.contract(maria, network.offer(joao, "25"));
        network.trades.openDispute(maria, trade.id(), "Atrasou");

        network.admin.resolveDispute(trade.id(), DisputeDecision.FAVOR_VENDEDOR);

        assertThat(network.wallets.wallet(joao).balance()).isEqualTo(Cu.of(25));
        assertThat(network.admin.ledgerHealth().balanced()).isTrue();
    }

    @Test
    void naoParticipanteNaoVeNemConversaNaTroca() {
        var trade = network.trades.contract(maria, network.offer(joao, "10"));

        assertThatThrownBy(() -> network.trades.get(ana, trade.id())).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> network.trades.sendMessage(ana, trade.id(), "oi"))
                .isInstanceOf(ResourceNotFoundException.class);
        network.trades.sendMessage(joao, trade.id(), "Sábado às 10h?");
        assertThat(network.trades.messages(maria, trade.id())).hasSize(1);
    }

    @Test
    void avaliacaoUnicaPorParteEPendenciaVisivel() {
        var trade = network.completedTrade(maria, joao, "10", 5);

        assertThatThrownBy(() -> network.trades.review(maria, trade.id(), 4, "de novo"))
                .isInstanceOf(ConflictException.class);
        assertThat(network.trades.get(maria, trade.id()).reviewPendingFor(maria)).isFalse();
        assertThat(network.identity.publicProfile(joao).averageRating()).isEqualTo(5.0);
    }

    @Test
    void membroSuspensoNaoContrataNemPublica() {
        network.admin.setMemberStatus(maria, MemberStatus.SUSPENDED);
        var offerId = network.offer(joao, "10");

        assertThatThrownBy(() -> network.trades.contract(maria, offerId))
                .isInstanceOf(ForbiddenOperationException.class);
        assertThatThrownBy(() -> network.offer(maria, "10")).isInstanceOf(ForbiddenOperationException.class);
        assertThatThrownBy(() -> network.identity.login(network.memberEntity(maria).email().value(),
                TestNetwork.PASSWORD)).isInstanceOf(com.escambo.domain.shared.AuthenticationFailedException.class);
    }
}
