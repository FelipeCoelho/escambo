package com.escambo.domain.coin;

import com.escambo.domain.shared.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Valor em Coin Unidos (RN02): unidade única, no máximo 2 casas decimais
 * (permite meia hora = 5 CU, 0,5 CU etc.). Pode ser negativo em saldos.
 * Não é dinheiro e não tem conversão para reais (regra 1 do MVP).
 */
public record Cu(BigDecimal amount) implements Comparable<Cu> {

    public static final int SCALE = 2;
    public static final Cu ZERO = new Cu(BigDecimal.ZERO);

    public Cu {
        amount = Optional.ofNullable(amount)
                .filter(value -> value.stripTrailingZeros().scale() <= SCALE)
                .map(value -> value.setScale(SCALE, RoundingMode.UNNECESSARY))
                .orElseThrow(() -> new BusinessRuleException("Valor em CU deve ter no máximo 2 casas decimais"));
    }

    public static Cu of(String value) {
        return new Cu(new BigDecimal(value));
    }

    public static Cu of(long value) {
        return new Cu(BigDecimal.valueOf(value));
    }

    /** Preço de oferta: estritamente positivo. */
    public static Cu price(BigDecimal value) {
        var price = new Cu(value);
        Optional.of(price).filter(Cu::isPositive)
                .orElseThrow(() -> new BusinessRuleException("O preço deve ser maior que zero"));
        return price;
    }

    public Cu plus(Cu other) {
        return new Cu(amount.add(other.amount));
    }

    public Cu minus(Cu other) {
        return new Cu(amount.subtract(other.amount));
    }

    public Cu negate() {
        return new Cu(amount.negate());
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    public boolean isAtLeast(Cu other) {
        return compareTo(other) >= 0;
    }

    @Override
    public int compareTo(Cu other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " CU";
    }
}
