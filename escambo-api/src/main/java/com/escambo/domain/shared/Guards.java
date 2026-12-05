package com.escambo.domain.shared;

import java.util.Optional;

/** Guardas reutilizáveis das transições de domínio. */
public final class Guards {

    private Guards() {
    }

    public static void requireThat(boolean condition, String message) {
        Optional.of(condition).filter(Boolean::booleanValue)
                .orElseThrow(() -> new BusinessRuleException(message));
    }

    public static void requireAllowed(boolean condition, String message) {
        Optional.of(condition).filter(Boolean::booleanValue)
                .orElseThrow(() -> new ForbiddenOperationException(message));
    }

    public static String requireText(String value, int maxLength, String field) {
        return Optional.ofNullable(value)
                .map(String::trim)
                .filter(text -> !text.isEmpty() && text.length() <= maxLength)
                .orElseThrow(() -> new BusinessRuleException(
                        "%s é obrigatório(a) e deve ter até %d caracteres".formatted(field, maxLength)));
    }
}
