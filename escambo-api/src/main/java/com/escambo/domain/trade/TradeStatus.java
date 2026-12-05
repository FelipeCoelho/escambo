package com.escambo.domain.trade;

import java.util.EnumSet;
import java.util.Set;

/** Ciclo de vida da transação (seção 8). */
public enum TradeStatus {
    RESERVADA, CONCLUIDA, CANCELADA, EM_DISPUTA;

    /** Estados em que o preço continua bloqueado na carteira do comprador. */
    public static final Set<TradeStatus> HOLDS_COINS = EnumSet.of(RESERVADA, EM_DISPUTA);
}
