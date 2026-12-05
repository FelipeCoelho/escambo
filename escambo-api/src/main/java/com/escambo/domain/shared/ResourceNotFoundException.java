package com.escambo.domain.shared;

/** Inexistente ou inacessível ao solicitante — nunca revela recursos de terceiros (RN15). */
public final class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String resource) {
        super(resource + " não encontrado(a)");
    }
}
