package com.escambo.application.service;

import com.escambo.application.port.in.AdminUseCase;
import com.escambo.application.port.out.LedgerRepository;
import com.escambo.application.port.out.MemberRepository;
import com.escambo.application.port.out.OfferRepository;
import com.escambo.application.port.out.TradeRepository;
import com.escambo.application.port.out.TransactionRunner;
import com.escambo.domain.member.Member;
import com.escambo.domain.member.MemberStatus;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.shared.ResourceNotFoundException;
import com.escambo.domain.trade.DisputeDecision;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.util.Optional;

@RequiredArgsConstructor
public class AdminService implements AdminUseCase {

    private final TradeRepository trades;
    private final MemberRepository members;
    private final OfferRepository offers;
    private final LedgerRepository ledger;
    private final TradeService tradeService;
    private final TransactionRunner transactions;
    private final Clock clock;

    @Override
    public PageResult<Trade> disputes(PageQuery pageQuery) {
        return trades.findByStatus(TradeStatus.EM_DISPUTA, pageQuery);
    }

    /** Decisão a favor do vendedor liquida a troca; a favor do comprador libera a reserva. */
    @Override
    public Trade resolveDispute(String tradeId, DisputeDecision decision) {
        return transactions.inTransaction(() -> {
            var trade = trades.findById(tradeId).orElseThrow(() -> new ResourceNotFoundException("Troca"));
            trade.resolveDispute(decision, clock.instant());
            return Optional.of(trade)
                    .filter(resolved -> resolved.status() == TradeStatus.CONCLUIDA)
                    .map(tradeService::settle)
                    .orElseGet(() -> trades.save(trade));
        });
    }

    @Override
    public Member setMemberStatus(String memberId, MemberStatus status) {
        var member = members.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Membro"));
        return members.save(member.withStatus(status));
    }

    @Override
    public Offer setOfferActive(String offerId, boolean active) {
        var offer = offers.findById(offerId).orElseThrow(() -> new ResourceNotFoundException("Oferta"));
        return offers.save(offer.withActive(active, clock.instant()));
    }

    /** Auditoria: em crédito mútuo puro a soma de todos os saldos é sempre zero. */
    @Override
    public LedgerHealth ledgerHealth() {
        var total = ledger.totalSum();
        return new LedgerHealth(total, ledger.countEntries(), members.count(),
                trades.countByStatus(TradeStatus.EM_DISPUTA), total.amount().signum() == 0);
    }
}
