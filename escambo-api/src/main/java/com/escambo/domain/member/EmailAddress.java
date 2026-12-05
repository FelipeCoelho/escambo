package com.escambo.domain.member;

import com.escambo.domain.shared.BusinessRuleException;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public record EmailAddress(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public EmailAddress {
        value = Optional.ofNullable(value)
                .map(raw -> raw.trim().toLowerCase(Locale.ROOT))
                .filter(normalized -> FORMAT.matcher(normalized).matches())
                .orElseThrow(() -> new BusinessRuleException("E-mail inválido"));
    }
}
