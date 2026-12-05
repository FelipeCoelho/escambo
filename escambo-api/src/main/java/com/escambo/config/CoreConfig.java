package com.escambo.config;

import com.escambo.application.port.in.AdminUseCase;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.OfferUseCase;
import com.escambo.application.port.in.TradeUseCase;
import com.escambo.application.port.in.WalletUseCase;
import com.escambo.application.port.out.AccountLock;
import com.escambo.application.port.out.LedgerRepository;
import com.escambo.application.port.out.MemberRepository;
import com.escambo.application.port.out.MessageRepository;
import com.escambo.application.port.out.OfferRepository;
import com.escambo.application.port.out.PasswordHasher;
import com.escambo.application.port.out.ReviewRepository;
import com.escambo.application.port.out.TokenIssuer;
import com.escambo.application.port.out.TradeRepository;
import com.escambo.application.port.out.TransactionRunner;
import com.escambo.application.service.AdminService;
import com.escambo.application.service.IdentityService;
import com.escambo.application.service.OfferService;
import com.escambo.application.service.TradeService;
import com.escambo.application.service.WalletCalculator;
import com.escambo.application.service.WalletService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

/**
 * Composição do hexágono: o núcleo não conhece Spring; aqui os adaptadores
 * das portas de saída são encaixados nos casos de uso.
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
public class CoreConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    WalletCalculator walletCalculator(LedgerRepository ledger, TradeRepository trades, ReviewRepository reviews) {
        return new WalletCalculator(ledger, trades, reviews);
    }

    @Bean
    IdentityUseCase identityUseCase(MemberRepository members, ReviewRepository reviews, PasswordHasher hasher,
                                    TokenIssuer tokens, Clock clock) {
        return new IdentityService(members, reviews, hasher, tokens, clock);
    }

    @Bean
    OfferUseCase offerUseCase(OfferRepository offers, MemberRepository members, Clock clock) {
        return new OfferService(offers, members, clock);
    }

    @Bean
    WalletUseCase walletUseCase(WalletCalculator calculator, LedgerRepository ledger, AppProperties properties) {
        return new WalletService(calculator, ledger, properties.trades().autoConfirmWindow());
    }

    @Bean
    @SuppressWarnings("java:S107")
    TradeService tradeService(TradeRepository trades, OfferRepository offers, MemberRepository members,
                              LedgerRepository ledger, ReviewRepository reviews, MessageRepository messages,
                              WalletCalculator calculator, AccountLock accountLock, TransactionRunner transactions,
                              Clock clock, AppProperties properties) {
        return new TradeService(trades, offers, members, ledger, reviews, messages, calculator, accountLock,
                transactions, clock, properties.trades().autoConfirmWindow());
    }

    @Bean
    AdminUseCase adminUseCase(TradeRepository trades, MemberRepository members, OfferRepository offers,
                              LedgerRepository ledger, TradeService tradeService, TransactionRunner transactions,
                              Clock clock) {
        return new AdminService(trades, members, offers, ledger, tradeService, transactions, clock);
    }
}
