package com.escambo.application.port.in;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.coin.Wallet;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;

public interface WalletUseCase {

    Wallet wallet(String memberId);

    PageResult<LedgerEntry> statement(String memberId, PageQuery pageQuery);

    EconomyRules rules();

    record EconomyRules(String currency, Cu baseCreditLimit, Cu trustedCreditLimit, int tradesToTrust,
                        int goodRating, Cu suggestedHourlyReference, long autoConfirmDays) {
    }
}
