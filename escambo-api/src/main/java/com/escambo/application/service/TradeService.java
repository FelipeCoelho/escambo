package com.escambo.application.service;

import com.escambo.application.port.in.TradeUseCase;
import com.escambo.application.port.out.AccountLock;
import com.escambo.application.port.out.LedgerRepository;
import com.escambo.application.port.out.MemberRepository;
import com.escambo.application.port.out.MessageRepository;
import com.escambo.application.port.out.OfferRepository;
import com.escambo.application.port.out.ReviewRepository;
import com.escambo.application.port.out.TradeRepository;
import com.escambo.application.port.out.TransactionRunner;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.member.Member;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.shared.ForbiddenOperationException;
import com.escambo.domain.shared.Guards;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.shared.ResourceNotFoundException;
import com.escambo.domain.trade.Message;
import com.escambo.domain.trade.Review;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@RequiredArgsConstructor
public class TradeService implements TradeUseCase {

    private final TradeRepository trades;
    private final OfferRepository offers;
    private final MemberRepository members;
    private final LedgerRepository ledger;
    private final ReviewRepository reviews;
    private final MessageRepository messages;
    private final WalletCalculator wallets;
    private final AccountLock accountLock;
    private final TransactionRunner transactions;
    private final Clock clock;
    private final Duration autoConfirmWindow;

    /**
     * Contratar: verifica o limite e reserva os CU na mesma transação, com a
     * carteira do comprador travada contra compras simultâneas (RN06).
     */
    @Override
    public Trade contract(String buyerId, String offerId) {
        activeMember(buyerId);
        var offer = offers.findById(offerId).orElseThrow(() -> new ResourceNotFoundException("Oferta"));
        activeMember(offer.ownerId());
        return transactions.inTransaction(() -> {
            accountLock.lock(buyerId);
            var trade = Trade.reserve(offer, buyerId, clock.instant());
            Guards.requireThat(wallets.walletOf(buyerId).canReserve(trade.price()),
                    "Saldo insuficiente: a compra ultrapassaria o seu limite de crédito");
            return trades.save(trade);
        });
    }

    @Override
    public TradeDetails get(String memberId, String tradeId) {
        var trade = participantTrade(memberId, tradeId);
        return new TradeDetails(trade, reviews.findByTrade(trade.id()));
    }

    @Override
    public PageResult<Trade> mine(String memberId, PageQuery pageQuery) {
        return trades.findByParticipant(memberId, pageQuery);
    }

    @Override
    public Trade markDelivered(String sellerId, String tradeId) {
        return change(sellerId, tradeId, trade -> trade.markDelivered(sellerId, clock.instant()));
    }

    /** Confirmar libera os CU: a liquidação e a mudança de status são atômicas (RN04). */
    @Override
    public Trade confirm(String buyerId, String tradeId) {
        return transactions.inTransaction(() -> {
            var trade = participantTrade(buyerId, tradeId);
            trade.confirm(buyerId, clock.instant());
            return settle(trade);
        });
    }

    @Override
    public Trade requestCancel(String memberId, String tradeId) {
        return change(memberId, tradeId, trade -> trade.requestCancel(memberId, clock.instant()));
    }

    @Override
    public Trade openDispute(String memberId, String tradeId, String reason) {
        return change(memberId, tradeId, trade -> trade.openDispute(memberId, reason));
    }

    /** Uma avaliação por parte e por troca; nunca do próprio membro (RN14). */
    @Override
    public Review review(String memberId, String tradeId, int rating, String comment) {
        var trade = participantTrade(memberId, tradeId);
        Optional.of(reviews.existsByTradeAndAuthor(tradeId, memberId)).filter(exists -> !exists)
                .orElseThrow(() -> new ConflictException("Você já avaliou esta troca"));
        return reviews.save(Review.of(trade, memberId, rating, comment, clock.instant()));
    }

    @Override
    public List<Message> messages(String memberId, String tradeId) {
        return messages.findByTrade(participantTrade(memberId, tradeId).id());
    }

    @Override
    public Message sendMessage(String memberId, String tradeId, String text) {
        return messages.save(Message.send(participantTrade(memberId, tradeId), memberId, text, clock.instant()));
    }

    @Override
    public int autoConfirmExpired(Instant now) {
        return (int) trades.findDeliveredUntil(now.minus(autoConfirmWindow)).stream()
                .filter(candidate -> transactions.inTransaction(() -> trades.findById(candidate.id())
                        .filter(trade -> trade.autoConfirmIfExpired(now, autoConfirmWindow))
                        .map(this::settle)
                        .isPresent()))
                .count();
    }

    /** Liquidação: dois lançamentos que somam zero, gravados junto com a troca. */
    Trade settle(Trade trade) {
        Guards.requireThat(trade.status() == TradeStatus.CONCLUIDA, "Só trocas concluídas são liquidadas");
        ledger.append(LedgerEntry.settlement(trade.id(), trade.buyerId(), trade.sellerId(), trade.price(),
                trade.offerTitle(), clock.instant()));
        return trades.save(trade);
    }

    private Trade change(String memberId, String tradeId, Consumer<Trade> transition) {
        var trade = participantTrade(memberId, tradeId);
        transition.accept(trade);
        return trades.save(trade);
    }

    /** Quem não participa recebe "não encontrado" (RN15). */
    private Trade participantTrade(String memberId, String tradeId) {
        return trades.findById(tradeId)
                .filter(trade -> trade.isParticipant(memberId))
                .orElseThrow(() -> new ResourceNotFoundException("Troca"));
    }

    private Member activeMember(String memberId) {
        return members.findById(memberId)
                .filter(Member::isActive)
                .orElseThrow(() -> new ForbiddenOperationException("Conta suspensa ou inexistente"));
    }
}
