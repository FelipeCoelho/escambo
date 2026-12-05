package com.escambo.application.port.in;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.member.Member;
import com.escambo.domain.member.MemberStatus;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.trade.DisputeDecision;
import com.escambo.domain.trade.Trade;

public interface AdminUseCase {

    PageResult<Trade> disputes(PageQuery pageQuery);

    Trade resolveDispute(String tradeId, DisputeDecision decision);

    Member setMemberStatus(String memberId, MemberStatus status);

    Offer setOfferActive(String offerId, boolean active);

    LedgerHealth ledgerHealth();

    record LedgerHealth(Cu totalSum, long entries, long members, long openDisputes, boolean balanced) {
    }
}
