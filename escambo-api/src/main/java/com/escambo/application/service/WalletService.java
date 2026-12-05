package com.escambo.application.service;

import com.escambo.application.port.in.WalletUseCase;
import com.escambo.application.port.out.LedgerRepository;
import com.escambo.domain.coin.CreditPolicy;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.coin.Wallet;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@RequiredArgsConstructor
public class WalletService implements WalletUseCase {

    private final WalletCalculator calculator;
    private final LedgerRepository ledger;
    private final Duration autoConfirmWindow;

    @Override
    public Wallet wallet(String memberId) {
        return calculator.walletOf(memberId);
    }

    @Override
    public PageResult<LedgerEntry> statement(String memberId, PageQuery pageQuery) {
        return ledger.statementOf(memberId, pageQuery);
    }

    @Override
    public EconomyRules rules() {
        return new EconomyRules("CU", CreditPolicy.BASE_LIMIT, CreditPolicy.TRUSTED_LIMIT,
                CreditPolicy.TRADES_TO_TRUST, CreditPolicy.GOOD_RATING, CreditPolicy.SUGGESTED_HOURLY_REFERENCE,
                autoConfirmWindow.toDays());
    }
}
