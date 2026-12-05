package com.escambo.adapter.in.web.offer;

import com.escambo.adapter.in.web.MemberNames;
import com.escambo.adapter.in.web.PageResponse;
import com.escambo.adapter.in.web.offer.OfferDtos.CategoryResponse;
import com.escambo.adapter.in.web.offer.OfferDtos.OfferRequest;
import com.escambo.adapter.in.web.offer.OfferDtos.OfferResponse;
import com.escambo.application.port.in.OfferUseCase;
import com.escambo.application.port.in.OfferUseCase.OfferCommand;
import com.escambo.application.port.in.WalletUseCase;
import com.escambo.application.port.in.WalletUseCase.EconomyRules;
import com.escambo.application.port.out.OfferRepository.OfferFilter;
import com.escambo.domain.shared.PageQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Ofertas", description = "Vitrine de serviços e produtos em CU")
@RequiredArgsConstructor
public class OfferController {

    private final OfferUseCase offers;
    private final WalletUseCase wallets;
    private final MemberNames memberNames;

    @GetMapping("/categories")
    @SecurityRequirements
    @Operation(summary = "Categorias da vitrine")
    public List<CategoryResponse> categories() {
        return offers.categories().stream().map(CategoryResponse::from).toList();
    }

    @GetMapping("/economy/rules")
    @SecurityRequirements
    @Operation(summary = "Regras da economia: limites de crédito, referência 1h ≈ 10 CU, confirmação automática")
    public RulesResponse rules() {
        return RulesResponse.from(wallets.rules());
    }

    public record RulesResponse(String currency, BigDecimal baseCreditLimit, BigDecimal trustedCreditLimit,
                                int tradesToTrust, int goodRating, BigDecimal suggestedHourlyReference,
                                long autoConfirmDays) {

        static RulesResponse from(EconomyRules rules) {
            return new RulesResponse(rules.currency(), rules.baseCreditLimit().amount(),
                    rules.trustedCreditLimit().amount(), rules.tradesToTrust(), rules.goodRating(),
                    rules.suggestedHourlyReference().amount(), rules.autoConfirmDays());
        }
    }

    @GetMapping("/offers")
    @SecurityRequirements
    @Operation(summary = "Buscar ofertas ativas por categoria, bairro e texto")
    public PageResponse<OfferResponse> search(@RequestParam(required = false) String category,
                                              @RequestParam(required = false) String neighborhood,
                                              @RequestParam(required = false) String q,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        var names = memberNames.lookup();
        return PageResponse.of(offers.search(new OfferFilter(category, neighborhood, q), new PageQuery(page, size)),
                offer -> OfferResponse.from(offer, names));
    }

    @GetMapping("/offers/{offerId}")
    @SecurityRequirements
    @Operation(summary = "Detalhe de uma oferta ativa")
    @ApiResponse(responseCode = "404", description = "Oferta inexistente ou inativa")
    public OfferResponse get(@PathVariable String offerId) {
        return OfferResponse.from(offers.get(offerId), memberNames.lookup());
    }

    @GetMapping("/me/offers")
    @Operation(summary = "Minhas ofertas (ativas e pausadas)")
    public List<OfferResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        var names = memberNames.lookup();
        return offers.mine(jwt.getSubject()).stream().map(offer -> OfferResponse.from(offer, names)).toList();
    }

    @PostMapping("/offers")
    @Operation(summary = "Publicar oferta com preço livre em CU")
    @ApiResponse(responseCode = "201", description = "Oferta publicada")
    public ResponseEntity<OfferResponse> publish(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody OfferRequest request) {
        var offer = offers.publish(jwt.getSubject(), toCommand(request));
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(offer.id()).toUri();
        return ResponseEntity.created(location).body(OfferResponse.from(offer, memberNames.lookup()));
    }

    @PutMapping("/offers/{offerId}")
    @Operation(summary = "Atualizar ou pausar a própria oferta (trocas já contratadas mantêm o preço — RN03)")
    public OfferResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable String offerId,
                                @Valid @RequestBody OfferRequest request) {
        return OfferResponse.from(offers.update(jwt.getSubject(), offerId, toCommand(request)), memberNames.lookup());
    }

    private static OfferCommand toCommand(OfferRequest request) {
        return new OfferCommand(request.type(), request.title(), request.description(), request.categoryCode(),
                request.price(), request.photoUrl(), request.active());
    }
}
