package com.escambo.support;

import com.escambo.adapter.out.persistence.inmemory.InMemoryLedgerRepository;
import com.escambo.adapter.out.persistence.inmemory.InMemoryMemberRepository;
import com.escambo.adapter.out.persistence.inmemory.InMemoryMessageRepository;
import com.escambo.adapter.out.persistence.inmemory.InMemoryOfferRepository;
import com.escambo.adapter.out.persistence.inmemory.InMemoryReviewRepository;
import com.escambo.adapter.out.persistence.inmemory.InMemoryTradeRepository;
import com.escambo.adapter.out.persistence.inmemory.SerializedTransactionRunner;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.IdentityUseCase.RegisterCommand;
import com.escambo.application.port.in.OfferUseCase;
import com.escambo.application.port.in.OfferUseCase.OfferCommand;
import com.escambo.application.port.out.PasswordHasher;
import com.escambo.application.port.out.TokenIssuer;
import com.escambo.application.service.AdminService;
import com.escambo.application.service.IdentityService;
import com.escambo.application.service.OfferService;
import com.escambo.application.service.TradeService;
import com.escambo.application.service.WalletCalculator;
import com.escambo.application.service.WalletService;
import com.escambo.domain.member.Member;
import com.escambo.domain.offer.OfferType;
import com.escambo.domain.trade.Trade;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Rede Escambo completa com adaptadores em memória — sem banco e sem tela (Cockburn, passos 3 e 4). */
public final class TestNetwork {

    public static final String PASSWORD = "Senha2026forte";
    public static final Duration AUTO_CONFIRM = Duration.ofDays(7);

    public final MutableClock clock = new MutableClock(Instant.parse("2026-12-05T12:00:00Z"));
    public final InMemoryMemberRepository members = new InMemoryMemberRepository();
    public final InMemoryOfferRepository offerRepository = new InMemoryOfferRepository();
    public final InMemoryTradeRepository tradeRepository = new InMemoryTradeRepository();
    public final InMemoryLedgerRepository ledger = new InMemoryLedgerRepository();
    public final InMemoryReviewRepository reviews = new InMemoryReviewRepository();
    public final InMemoryMessageRepository messages = new InMemoryMessageRepository();
    public final SerializedTransactionRunner transactions = new SerializedTransactionRunner();

    private final PasswordHasher hasher = new PasswordHasher() {
        @Override
        public String hash(String rawPassword) {
            return "hash:" + rawPassword;
        }

        @Override
        public boolean matches(String rawPassword, String hash) {
            return hash.equals("hash:" + rawPassword);
        }
    };
    private final TokenIssuer tokens = member -> new TokenIssuer.IssuedToken("token-" + member.id(), 3600);

    public final WalletCalculator calculator = new WalletCalculator(ledger, tradeRepository, reviews);
    public final IdentityUseCase identity = new IdentityService(members, reviews, hasher, tokens, clock);
    public final OfferUseCase offers = new OfferService(offerRepository, members, clock);
    public final WalletService wallets = new WalletService(calculator, ledger, AUTO_CONFIRM);
    public final TradeService trades = new TradeService(tradeRepository, offerRepository, members, ledger, reviews,
            messages, calculator, transactions, transactions, clock, AUTO_CONFIRM);
    public final AdminService admin = new AdminService(tradeRepository, members, offerRepository, ledger, trades,
            transactions, clock);

    private final AtomicInteger sequence = new AtomicInteger();

    public String member(String name) {
        var email = "%s%d@teste.local".formatted(name.toLowerCase(), sequence.incrementAndGet());
        return identity.register(new RegisterCommand(email, PASSWORD, name, null, "Centro", List.of())).member().id();
    }

    public String offer(String ownerId, String price) {
        return offers.publish(ownerId, new OfferCommand(OfferType.SERVICO, "Serviço de " + price,
                "Descrição do serviço", "REPAROS", new BigDecimal(price), null, true)).id();
    }

    /** Contrata, entrega, confirma e avalia as duas partes com a nota informada. */
    public Trade completedTrade(String buyerId, String sellerId, String price, int rating) {
        var trade = trades.contract(buyerId, offer(sellerId, price));
        trades.markDelivered(sellerId, trade.id());
        var confirmed = trades.confirm(buyerId, trade.id());
        trades.review(buyerId, trade.id(), rating, "ok");
        trades.review(sellerId, trade.id(), rating, "ok");
        return confirmed;
    }

    public Member memberEntity(String id) {
        return members.findById(id).orElseThrow();
    }
}
