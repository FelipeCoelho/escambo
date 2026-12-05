package com.escambo.adapter.in.web.trade;

import com.escambo.adapter.in.web.MemberNames;
import com.escambo.adapter.in.web.PageResponse;
import com.escambo.adapter.in.web.trade.TradeDtos.ContractRequest;
import com.escambo.adapter.in.web.trade.TradeDtos.DisputeRequest;
import com.escambo.adapter.in.web.trade.TradeDtos.MessageRequest;
import com.escambo.adapter.in.web.trade.TradeDtos.MessageResponse;
import com.escambo.adapter.in.web.trade.TradeDtos.ReviewRequest;
import com.escambo.adapter.in.web.trade.TradeDtos.ReviewResponse;
import com.escambo.adapter.in.web.trade.TradeDtos.TradeResponse;
import com.escambo.application.port.in.TradeUseCase;
import com.escambo.config.AppProperties;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.trade.Trade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1/trades")
@Tag(name = "Trocas", description = "Contratar → reservar CU → entregar → confirmar → liquidar → avaliar")
@RequiredArgsConstructor
public class TradeController {

    private final TradeUseCase trades;
    private final MemberNames memberNames;
    private final AppProperties properties;

    @PostMapping
    @Operation(summary = "Contratar/comprar uma oferta: os CU ficam reservados")
    @ApiResponse(responseCode = "201", description = "Troca reservada")
    @ApiResponse(responseCode = "422", description = "Limite de crédito excedido ou oferta própria/indisponível")
    public ResponseEntity<TradeResponse> contract(@AuthenticationPrincipal Jwt jwt,
                                                  @Valid @RequestBody ContractRequest request) {
        var trade = trades.contract(jwt.getSubject(), request.offerId());
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(trade.id()).toUri();
        return ResponseEntity.created(location).body(respond(trade, jwt));
    }

    @GetMapping
    @Operation(summary = "Minhas trocas (como comprador ou vendedor)")
    public PageResponse<TradeResponse> mine(@AuthenticationPrincipal Jwt jwt,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        var names = memberNames.lookup();
        return PageResponse.of(trades.mine(jwt.getSubject(), new PageQuery(page, size)),
                trade -> TradeResponse.from(trades.get(jwt.getSubject(), trade.id()), jwt.getSubject(), window(), names));
    }

    @GetMapping("/{tradeId}")
    @Operation(summary = "Detalhe da troca")
    @ApiResponse(responseCode = "404", description = "Inexistente ou o membro não participa")
    public TradeResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId) {
        return TradeResponse.from(trades.get(jwt.getSubject(), tradeId), jwt.getSubject(), window(),
                memberNames.lookup());
    }

    @PostMapping("/{tradeId}/delivery")
    @Operation(summary = "Vendedor marca como concluído (inicia o prazo de confirmação automática)")
    public TradeResponse deliver(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId) {
        return respond(trades.markDelivered(jwt.getSubject(), tradeId), jwt);
    }

    @PostMapping("/{tradeId}/confirmation")
    @Operation(summary = "Comprador confirma a entrega: os CU vão para o vendedor")
    public TradeResponse confirm(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId) {
        return respond(trades.confirm(jwt.getSubject(), tradeId), jwt);
    }

    @PostMapping("/{tradeId}/cancellation")
    @Operation(summary = "Pedir cancelamento (efetiva quando as duas partes pedem)")
    public TradeResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId) {
        return respond(trades.requestCancel(jwt.getSubject(), tradeId), jwt);
    }

    @PostMapping("/{tradeId}/dispute")
    @Operation(summary = "Abrir disputa para mediação do administrador")
    public TradeResponse dispute(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId,
                                 @Valid @RequestBody DisputeRequest request) {
        return respond(trades.openDispute(jwt.getSubject(), tradeId, request.reason()), jwt);
    }

    @PostMapping("/{tradeId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Avaliar a outra parte (1 a 5) após a troca concluída")
    @ApiResponse(responseCode = "409", description = "Avaliação já registrada")
    public ReviewResponse review(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId,
                                 @Valid @RequestBody ReviewRequest request) {
        return ReviewResponse.from(trades.review(jwt.getSubject(), tradeId, request.rating(), request.comment()),
                memberNames.lookup());
    }

    @GetMapping("/{tradeId}/messages")
    @Operation(summary = "Mensagens do chat da troca")
    public List<MessageResponse> messages(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId) {
        var names = memberNames.lookup();
        return trades.messages(jwt.getSubject(), tradeId).stream()
                .map(message -> MessageResponse.from(message, jwt.getSubject(), names)).toList();
    }

    @PostMapping("/{tradeId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar mensagem para combinar dia e hora")
    public MessageResponse send(@AuthenticationPrincipal Jwt jwt, @PathVariable String tradeId,
                                @Valid @RequestBody MessageRequest request) {
        return MessageResponse.from(trades.sendMessage(jwt.getSubject(), tradeId, request.text()), jwt.getSubject(),
                memberNames.lookup());
    }

    private TradeResponse respond(Trade trade, Jwt jwt) {
        return TradeResponse.from(trades.get(jwt.getSubject(), trade.id()), jwt.getSubject(), window(),
                memberNames.lookup());
    }

    private Duration window() {
        return properties.trades().autoConfirmWindow();
    }
}
