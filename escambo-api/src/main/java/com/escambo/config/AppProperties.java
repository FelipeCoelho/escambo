package com.escambo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties("escambo")
public record AppProperties(
        @DefaultValue Security security,
        @DefaultValue Cors cors,
        @DefaultValue Trades trades,
        @DefaultValue Bootstrap bootstrap) {

    public record Security(@DefaultValue Jwt jwt) {
    }

    public record Jwt(String secret, @DefaultValue("escambo") String issuer, @DefaultValue("PT1H") Duration ttl) {
    }

    /**
     * {@code allowedOrigins}: lista explícita (produção). {@code allowedOriginPatterns}:
     * padrões com porta curinga, ex. {@code http://localhost:[*]} — usados só no perfil dev.
     */
    public record Cors(@DefaultValue({"http://localhost:4200", "http://127.0.0.1:4200"}) List<String> allowedOrigins,
                       @DefaultValue List<String> allowedOriginPatterns) {
    }

    /** Regra 6: confirmação automática após 7 dias sem resposta do comprador. */
    public record Trades(@DefaultValue("P7D") Duration autoConfirmWindow) {
    }

    public record Bootstrap(String adminEmail, String adminPassword) {
    }
}
