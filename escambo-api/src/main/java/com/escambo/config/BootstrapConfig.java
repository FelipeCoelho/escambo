package com.escambo.config;

import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.domain.member.Role;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@Configuration(proxyBeanMethods = false)
public class BootstrapConfig {

    @Bean
    ApplicationRunner bootstrapAdmin(IdentityUseCase identity, AppProperties properties) {
        return args -> Optional.ofNullable(properties.bootstrap().adminEmail())
                .filter(email -> !email.isBlank())
                .ifPresent(email -> identity.ensureAdmin(email, properties.bootstrap().adminPassword(),
                        "Administração Escambo", Role.ADMIN));
    }
}
