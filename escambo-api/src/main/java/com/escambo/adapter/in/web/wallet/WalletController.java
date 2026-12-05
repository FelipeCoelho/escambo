package com.escambo.adapter.in.web.wallet;

import com.escambo.adapter.in.web.PageResponse;
import com.escambo.application.port.in.WalletUseCase;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.coin.Wallet;
import com.escambo.domain.shared.PageQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/wallet")
@Tag(name = "Carteira", description = "Saldo, reservas, limite e extrato — calculados do livro-razão")
@RequiredArgsConstructor
public class WalletController {

    private final WalletUseCase wallets;

    public record WalletResponse(BigDecimal balance, BigDecimal reserved, BigDecimal available,
                                 BigDecimal creditLimit, BigDecimal floor, boolean atLimit) {

        static WalletResponse from(Wallet wallet) {
            return new WalletResponse(wallet.balance().amount(), wallet.reserved().amount(),
                    wallet.available().amount(), wallet.creditLimit().amount(), wallet.floor().amount(),
                    wallet.isAtLimit());
        }
    }

    public record StatementEntryResponse(String id, String tradeId, BigDecimal amount, String description,
                                         Instant createdAt) {

        static StatementEntryResponse from(LedgerEntry entry) {
            return new StatementEntryResponse(entry.id(), entry.tradeId(), entry.amount().amount(),
                    entry.description(), entry.createdAt());
        }
    }

    @GetMapping
    @Operation(summary = "Minha carteira de Coin Unidos")
    public WalletResponse wallet(@AuthenticationPrincipal Jwt jwt) {
        return WalletResponse.from(wallets.wallet(jwt.getSubject()));
    }

    @GetMapping("/statement")
    @Operation(summary = "Extrato (lançamentos liquidados, do mais recente)")
    public PageResponse<StatementEntryResponse> statement(@AuthenticationPrincipal Jwt jwt,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(wallets.statement(jwt.getSubject(), new PageQuery(page, size)),
                StatementEntryResponse::from);
    }
}
