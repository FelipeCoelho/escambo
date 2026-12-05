package com.escambo.domain.coin;

import com.escambo.domain.shared.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuAndWalletTest {

    @Test
    void cuTemNoMaximoDuasCasasDecimais() {
        assertThat(Cu.of("12.5").amount()).isEqualByComparingTo("12.50");
        assertThatThrownBy(() -> Cu.of("1.005")).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> Cu.price(BigDecimal.ZERO)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void novoMembroPodeFicarAteMenos50() {
        var wallet = new Wallet("m", Cu.ZERO, Cu.ZERO, CreditPolicy.BASE_LIMIT);

        assertThat(wallet.canReserve(Cu.of(50))).isTrue();
        assertThat(wallet.canReserve(Cu.of("50.01"))).isFalse();
    }

    @Test
    void reservadoReduzODisponivel() {
        var wallet = new Wallet("m", Cu.of(50), Cu.of(32), CreditPolicy.BASE_LIMIT);

        assertThat(wallet.available()).isEqualTo(Cu.of(18));
        assertThat(wallet.canReserve(Cu.of(68))).isTrue();
        assertThat(wallet.canReserve(Cu.of(69))).isFalse();
    }

    @Test
    void limiteSobePara100DepoisDe5TrocasBemAvaliadas() {
        assertThat(CreditPolicy.creditLimitFor(4)).isEqualTo(CreditPolicy.BASE_LIMIT);
        assertThat(CreditPolicy.creditLimitFor(5)).isEqualTo(Cu.of(100));
    }

    @Test
    void liquidacaoGeraDoisLancamentosQueSomamZero() {
        var entries = LedgerEntry.settlement("t", "comprador", "vendedor", Cu.of(32), "Conserto",
                java.time.Instant.EPOCH);

        assertThat(entries).hasSize(2);
        assertThat(entries.stream().map(LedgerEntry::amount).reduce(Cu.ZERO, Cu::plus)).isEqualTo(Cu.ZERO);
        assertThat(entries.getFirst().accountId()).isEqualTo("comprador");
        assertThat(entries.getFirst().amount()).isEqualTo(Cu.of(-32));
    }
}
