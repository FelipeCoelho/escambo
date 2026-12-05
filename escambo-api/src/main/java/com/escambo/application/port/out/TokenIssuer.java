package com.escambo.application.port.out;

import com.escambo.domain.member.Member;

public interface TokenIssuer {

    IssuedToken issue(Member member);

    record IssuedToken(String value, long expiresInSeconds) {
    }
}
