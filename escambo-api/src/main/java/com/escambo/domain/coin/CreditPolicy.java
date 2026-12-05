package com.escambo.domain.coin;

/**
 * Opção B do MVP: saldo negativo limitado. Novo membro pode ficar até
 * -50 CU; depois de 5 trocas bem avaliadas, até -100 CU (regra 4).
 */
public final class CreditPolicy {

    public static final Cu BASE_LIMIT = Cu.of(50);
    public static final Cu TRUSTED_LIMIT = Cu.of(100);
    public static final int TRADES_TO_TRUST = 5;
    public static final int GOOD_RATING = 4;
    /** Referência sugerida — não é regra: 1 hora de trabalho ≈ 10 CU (regra 3). */
    public static final Cu SUGGESTED_HOURLY_REFERENCE = Cu.of(10);

    private CreditPolicy() {
    }

    public static Cu creditLimitFor(long wellRatedTrades) {
        return wellRatedTrades >= TRADES_TO_TRUST ? TRUSTED_LIMIT : BASE_LIMIT;
    }
}
