package com.escambo.domain.shared;

public final class AuthenticationFailedException extends DomainException {

    public AuthenticationFailedException() {
        super("Credenciais inválidas");
    }
}
