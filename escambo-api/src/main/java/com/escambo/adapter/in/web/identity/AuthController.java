package com.escambo.adapter.in.web.identity;

import com.escambo.adapter.in.web.identity.IdentityDtos.LoginRequest;
import com.escambo.adapter.in.web.identity.IdentityDtos.RegisterRequest;
import com.escambo.adapter.in.web.identity.IdentityDtos.SessionResponse;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.IdentityUseCase.RegisterCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticação", description = "Cadastro e login de membros")
@SecurityRequirements
@RequiredArgsConstructor
public class AuthController {

    private final IdentityUseCase identity;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar membro (começa com saldo 0 CU)")
    @ApiResponse(responseCode = "201", description = "Conta criada e sessão iniciada")
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")
    public SessionResponse register(@Valid @RequestBody RegisterRequest request) {
        return SessionResponse.from(identity.register(new RegisterCommand(request.email(), request.password(),
                request.name(), request.phone(), request.neighborhood(), request.skills())));
    }

    @PostMapping("/login")
    @Operation(summary = "Entrar com e-mail e senha")
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou conta suspensa")
    public SessionResponse login(@Valid @RequestBody LoginRequest request) {
        return SessionResponse.from(identity.login(request.email(), request.password()));
    }
}
