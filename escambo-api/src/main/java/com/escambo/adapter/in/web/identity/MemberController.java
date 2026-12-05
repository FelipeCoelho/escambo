package com.escambo.adapter.in.web.identity;

import com.escambo.adapter.in.web.identity.IdentityDtos.MeResponse;
import com.escambo.adapter.in.web.identity.IdentityDtos.ProfileRequest;
import com.escambo.adapter.in.web.identity.IdentityDtos.PublicProfileResponse;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.IdentityUseCase.ProfileCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Membros", description = "Perfil próprio e perfil público")
@RequiredArgsConstructor
public class MemberController {

    private final IdentityUseCase identity;

    @GetMapping("/me")
    @Operation(summary = "Meu perfil")
    public MeResponse me(@AuthenticationPrincipal Jwt jwt) {
        return MeResponse.from(identity.me(jwt.getSubject()));
    }

    @PutMapping("/me")
    @Operation(summary = "Atualizar meu perfil (nome, bairro, telefone, habilidades)")
    public MeResponse update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfileRequest request) {
        return MeResponse.from(identity.updateProfile(jwt.getSubject(), new ProfileCommand(request.name(),
                request.phone(), request.neighborhood(), request.skills())));
    }

    @GetMapping("/members/{memberId}")
    @SecurityRequirements
    @Operation(summary = "Perfil público com reputação")
    public PublicProfileResponse publicProfile(@PathVariable String memberId) {
        return PublicProfileResponse.from(identity.publicProfile(memberId));
    }
}
