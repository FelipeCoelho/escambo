package com.escambo.application;

import com.escambo.application.port.in.IdentityUseCase.RegisterCommand;
import com.escambo.application.port.in.OfferUseCase.OfferCommand;
import com.escambo.application.port.out.OfferRepository.OfferFilter;
import com.escambo.domain.offer.OfferType;
import com.escambo.domain.shared.AuthenticationFailedException;
import com.escambo.domain.shared.BusinessRuleException;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.ResourceNotFoundException;
import com.escambo.support.TestNetwork;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdentityAndOfferServiceTest {

    private final TestNetwork network = new TestNetwork();

    @Test
    void cadastroValidaEmailSenhaEDuplicidade() {
        network.identity.register(new RegisterCommand("maria@teste.local", TestNetwork.PASSWORD, "Maria", null,
                "Centro", List.of(" Costura ", "costura", "")));

        assertThatThrownBy(() -> network.identity.register(new RegisterCommand("MARIA@teste.local",
                TestNetwork.PASSWORD, "Outra", null, "Centro", List.of()))).isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> network.identity.register(new RegisterCommand("ana@teste.local", "curta", "Ana",
                null, "Centro", List.of()))).isInstanceOf(BusinessRuleException.class);
        assertThat(network.identity.login("maria@teste.local", TestNetwork.PASSWORD).member().skills())
                .containsExactly("Costura", "costura");
        assertThatThrownBy(() -> network.identity.login("maria@teste.local", "errada"))
                .isInstanceOf(AuthenticationFailedException.class);
    }

    @Test
    void novoMembroComecaComSaldoZero() {
        var id = network.member("Novo");

        var wallet = network.wallets.wallet(id);
        assertThat(wallet.balance().amount()).isZero();
        assertThat(wallet.floor().amount()).isEqualByComparingTo("-50");
    }

    @Test
    void buscaPorCategoriaBairroETexto() {
        var joao = network.member("Joao");
        network.offers.publish(joao, new OfferCommand(OfferType.SERVICO, "Conserto de vazamento", "Pia e torneira",
                "REPAROS", new BigDecimal("32"), null, true));
        network.offers.publish(joao, new OfferCommand(OfferType.PRODUTO, "Bolo", "Chocolate", "ALIMENTOS",
                new BigDecimal("15"), null, true));

        assertThat(network.offers.search(new OfferFilter("REPAROS", null, null), new PageQuery(0, 10)).items())
                .extracting("title").containsExactly("Conserto de vazamento");
        assertThat(network.offers.search(new OfferFilter(null, "centro", "TORNEIRA"), new PageQuery(0, 10))
                .totalItems()).isEqualTo(1);
        assertThat(network.offers.search(new OfferFilter(null, "Vila Nova", null), new PageQuery(0, 10))
                .totalItems()).isZero();
    }

    @Test
    void ofertaPausadaSaiDaVitrineEOutroMembroNaoEdita() {
        var joao = network.member("Joao");
        var maria = network.member("Maria");
        var offerId = network.offer(joao, "10");

        var command = new OfferCommand(OfferType.SERVICO, "Pausada", "x", "REPAROS", BigDecimal.TEN, null, false);
        assertThatThrownBy(() -> network.offers.update(maria, offerId, command))
                .isInstanceOf(ResourceNotFoundException.class);
        network.offers.update(joao, offerId, command);
        assertThatThrownBy(() -> network.offers.get(offerId)).isInstanceOf(ResourceNotFoundException.class);
    }
}
