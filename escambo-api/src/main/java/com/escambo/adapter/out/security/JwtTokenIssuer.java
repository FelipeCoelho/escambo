package com.escambo.adapter.out.security;

import com.escambo.application.port.out.TokenIssuer;
import com.escambo.config.AppProperties;
import com.escambo.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtTokenIssuer implements TokenIssuer {

    private final JwtEncoder encoder;
    private final AppProperties properties;
    private final Clock clock;

    @Override
    public IssuedToken issue(Member member) {
        var jwt = properties.security().jwt();
        var now = clock.instant();
        var claims = JwtClaimsSet.builder()
                .issuer(jwt.issuer())
                .subject(member.id())
                .issuedAt(now)
                .expiresAt(now.plus(jwt.ttl()))
                .claim("roles", List.of(member.role().name()))
                .build();
        var token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims));
        return new IssuedToken(token.getTokenValue(), jwt.ttl().toSeconds());
    }
}
