package com.escambo.application.service;

import com.escambo.application.port.out.LedgerRepository;
import com.escambo.application.port.out.ReviewRepository;
import com.escambo.application.port.out.TradeRepository;
import com.escambo.domain.coin.CreditPolicy;
import com.escambo.domain.coin.Cu;
import com.escambo.domain.coin.Wallet;
import com.escambo.domain.trade.Review;
import com.escambo.domain.trade.Trade;
import lombok.RequiredArgsConstructor;

/** Monta a carteira a partir das fontes da verdade: livro-razão, trocas abertas e reputação. */
@RequiredArgsConstructor
public class WalletCalculator {

    private final LedgerRepository ledger;
    private final TradeRepository trades;
    private final ReviewRepository reviews;

    public Wallet walletOf(String memberId) {
        var reserved = trades.findHoldingCoinsAsBuyer(memberId).stream()
                .map(Trade::price)
                .reduce(Cu.ZERO, Cu::plus);
        var wellRated = reviews.findByTarget(memberId).stream()
                .filter(review -> review.rating() >= CreditPolicy.GOOD_RATING)
                .map(Review::tradeId)
                .distinct()
                .count();
        return new Wallet(memberId, ledger.balanceOf(memberId), reserved, CreditPolicy.creditLimitFor(wellRated));
    }
}
