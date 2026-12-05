package com.escambo.adapter.in.scheduler;

import com.escambo.application.port.in.TradeUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Optional;

/** Adaptador primário agendado: regra 6, confirmação automática após o prazo. */
@Slf4j
@Component
@RequiredArgsConstructor
public class AutoConfirmScheduler {

    private final TradeUseCase trades;
    private final Clock clock;

    @Scheduled(fixedDelayString = "${escambo.trades.auto-confirm-check-interval:PT15M}", initialDelayString = "PT1M")
    public void run() {
        var confirmed = trades.autoConfirmExpired(clock.instant());
        Optional.of(confirmed).filter(count -> count > 0)
                .ifPresent(count -> log.info("Trocas confirmadas automaticamente: {}", count));
    }
}
