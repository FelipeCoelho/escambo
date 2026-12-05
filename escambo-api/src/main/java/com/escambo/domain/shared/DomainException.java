package com.escambo.domain.shared;

/** Raiz selada das exceções de domínio; o adaptador web traduz cada subtipo em status HTTP. */
public sealed class DomainException extends RuntimeException
        permits ResourceNotFoundException, BusinessRuleException, ConflictException,
        ForbiddenOperationException, AuthenticationFailedException {

    protected DomainException(String message) {
        super(message);
    }
}
