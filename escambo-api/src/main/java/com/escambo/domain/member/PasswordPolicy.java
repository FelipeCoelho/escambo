package com.escambo.domain.member;

import com.escambo.domain.shared.BusinessRuleException;

import java.util.Optional;

public final class PasswordPolicy {

    public static final int MIN_LENGTH = 10;

    private PasswordPolicy() {
    }

    public static String requireStrong(String rawPassword) {
        return Optional.ofNullable(rawPassword)
                .filter(password -> password.length() >= MIN_LENGTH)
                .filter(password -> password.chars().anyMatch(Character::isLetter))
                .filter(password -> password.chars().anyMatch(Character::isDigit))
                .orElseThrow(() -> new BusinessRuleException(
                        "A senha deve ter ao menos %d caracteres, com letras e números".formatted(MIN_LENGTH)));
    }
}
