package com.escambo.domain.coin;

import com.escambo.domain.shared.Ids;

import java.time.Instant;
import java.util.List;

/**
 * Lançamento imutável do livro-razão. Nunca é alterado nem removido; correções
 * usam lançamentos compensatórios (RN08).
 */
public record LedgerEntry(String id, String accountId, String tradeId, Cu amount, String description,
                          Instant createdAt) {

    /**
     * Liquidação de crédito mútuo: débito do comprador e crédito do vendedor
     * no mesmo valor — a soma é sempre zero e nenhuma moeda é criada (RN07).
     */
    public static List<LedgerEntry> settlement(String tradeId, String buyerId, String sellerId, Cu price,
                                               String title, Instant now) {
        return List.of(
                new LedgerEntry(Ids.newId(), buyerId, tradeId, price.negate(), "Pagamento: " + title, now),
                new LedgerEntry(Ids.newId(), sellerId, tradeId, price, "Recebimento: " + title, now));
    }
}
