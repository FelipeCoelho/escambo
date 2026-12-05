package com.escambo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    OpenAPI escamboOpenApi(@Value("${server.port:8080}") int port) {
        return new OpenAPI()
                .info(new Info()
                        .title("Escambo API")
                        .version("0.1.0")
                        .description("""
                                Troca de serviços e produtos com **Coin Unidos (CU)**, em crédito mútuo: \
                                ninguém compra CU com reais e a soma de todos os saldos é sempre zero.

                                Carteira calculada a partir do livro-razão; contratar reserva os CU; \
                                confirmar a entrega liquida a troca em dois lançamentos atômicos."""))
                .addServersItem(new Server().url("http://localhost:" + port).description("Local"))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
