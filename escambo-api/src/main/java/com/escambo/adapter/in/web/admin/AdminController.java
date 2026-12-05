package com.escambo.adapter.in.web.admin;

import com.escambo.adapter.in.web.MemberNames;
import com.escambo.adapter.in.web.PageResponse;
import com.escambo.application.port.in.AdminUseCase;
import com.escambo.application.port.in.AdminUseCase.LedgerHealth;
import com.escambo.domain.member.MemberStatus;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.trade.DisputeDecision;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Administração", description = "Disputas, bloqueios e auditoria do livro-razão (ADMIN)")
@RequiredArgsConstructor
public class AdminController {

    private final AdminUseCase admin;
    private final MemberNames memberNames;

    public record DisputeResponse(String tradeId, String offerTitle, BigDecimal price, String buyerName,
                                  String sellerName, String reason, TradeStatus status, Instant createdAt) {

        static DisputeResponse from(Trade trade, MemberNames.Lookup names) {
            return new DisputeResponse(trade.id(), trade.offerTitle(), trade.price().amount(),
                    names.of(trade.buyerId()).name(), names.of(trade.sellerId()).name(), trade.disputeReason(),
                    trade.status(), trade.createdAt());
        }
    }

    public record ResolutionRequest(@NotNull DisputeDecision decision) {
    }

    public record StatusRequest(@NotNull MemberStatus status) {
    }

    public record ActiveRequest(boolean active) {
    }

    public record LedgerHealthResponse(BigDecimal totalSum, long entries, long members, long openDisputes,
                                       boolean balanced) {

        static LedgerHealthResponse from(LedgerHealth health) {
            return new LedgerHealthResponse(health.totalSum().amount(), health.entries(), health.members(),
                    health.openDisputes(), health.balanced());
        }
    }

    @GetMapping("/disputes")
    @Operation(summary = "Trocas em disputa aguardando mediação")
    public PageResponse<DisputeResponse> disputes(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        var names = memberNames.lookup();
        return PageResponse.of(admin.disputes(new PageQuery(page, size)), trade -> DisputeResponse.from(trade, names));
    }

    @PostMapping("/trades/{tradeId}/resolution")
    @Operation(summary = "Resolver disputa: a favor do vendedor liquida; a favor do comprador libera a reserva")
    public DisputeResponse resolve(@PathVariable String tradeId, @Valid @RequestBody ResolutionRequest request) {
        return DisputeResponse.from(admin.resolveDispute(tradeId, request.decision()), memberNames.lookup());
    }

    @PatchMapping("/members/{memberId}/status")
    @Operation(summary = "Suspender ou reativar membro (RN12)")
    public void memberStatus(@PathVariable String memberId, @Valid @RequestBody StatusRequest request) {
        admin.setMemberStatus(memberId, request.status());
    }

    @PatchMapping("/offers/{offerId}/active")
    @Operation(summary = "Desativar oferta proibida (dinheiro, venda de CU, ilegal)")
    public void offerActive(@PathVariable String offerId, @RequestBody ActiveRequest request) {
        admin.setOfferActive(offerId, request.active());
    }

    @GetMapping("/ledger/health")
    @Operation(summary = "Auditoria: a soma de todos os saldos deve ser zero")
    public LedgerHealthResponse ledgerHealth() {
        return LedgerHealthResponse.from(admin.ledgerHealth());
    }
}
