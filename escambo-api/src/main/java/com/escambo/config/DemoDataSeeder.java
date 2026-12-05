package com.escambo.config;

import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.IdentityUseCase.RegisterCommand;
import com.escambo.application.port.in.OfferUseCase;
import com.escambo.application.port.in.OfferUseCase.OfferCommand;
import com.escambo.application.port.in.TradeUseCase;
import com.escambo.application.port.out.MemberRepository;
import com.escambo.domain.member.EmailAddress;
import com.escambo.domain.member.Role;
import com.escambo.domain.offer.OfferType;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.List;

/**
 * Reproduz o exemplo da seção 2 do documento: João conserta a pia de Maria
 * (32 CU), recebe, e compra um bolo da Ana (15 CU, reservado). Perfil "demo".
 * Idempotente: com MongoDB os dados persistem, então só semeia o banco vazio.
 */
@Configuration(proxyBeanMethods = false)
@Profile("demo")
public class DemoDataSeeder {

    static final String DEMO_PASSWORD = "Troca2026demo";

    @Bean
    ApplicationRunner seedDemo(IdentityUseCase identity, OfferUseCase offers, TradeUseCase trades,
                               MemberRepository members) {
        return args -> {
            identity.ensureAdmin("admin@escambo.local", DEMO_PASSWORD, "Administração Escambo", Role.ADMIN);
            if (members.findByEmail(new EmailAddress("joao@escambo.local")).isPresent()) {
                return;
            }
            var joao = register(identity, "joao", "João", "Centro", List.of("Hidráulica", "Reparos"));
            var maria = register(identity, "maria", "Maria", "Centro", List.of("Costura"));
            var ana = register(identity, "ana", "Ana", "Centro", List.of("Confeitaria"));
            var pedro = register(identity, "pedro", "Pedro", "Vila Nova", List.of("Violão", "Música"));

            var conserto = offers.publish(joao, new OfferCommand(OfferType.SERVICO, "Conserto de vazamento",
                    "Troca de reparo, sifão e vedação de torneiras. Levo as ferramentas.", "REPAROS",
                    new BigDecimal("32"), null, true));
            var bolo = offers.publish(ana, new OfferCommand(OfferType.PRODUTO, "Bolo caseiro de chocolate",
                    "Bolo de 1 kg com cobertura de brigadeiro. Retirar no Centro.", "ALIMENTOS",
                    new BigDecimal("15"), null, true));
            offers.publish(pedro, new OfferCommand(OfferType.SERVICO, "Aula de violão (1h)",
                    "Aula individual para iniciantes, violão disponível para empréstimo.", "AULAS",
                    new BigDecimal("20"), null, true));
            offers.publish(maria, new OfferCommand(OfferType.SERVICO, "Ajuste de barra e costura",
                    "Barras de calça, ajustes e pequenos consertos em roupas.", "ARTESANATO",
                    new BigDecimal("12.50"), null, true));

            var reparo = trades.contract(maria, conserto.id());
            trades.markDelivered(joao, reparo.id());
            trades.confirm(maria, reparo.id());
            trades.review(maria, reparo.id(), 5, "Resolveu rápido e deixou tudo limpo.");
            trades.review(joao, reparo.id(), 5, "Combinado certinho, recomendo.");
            trades.sendMessage(joao, trades.contract(joao, bolo.id()).id(), "Oi Ana! Posso retirar o bolo sábado?");
        };
    }

    private static String register(IdentityUseCase identity, String login, String name, String neighborhood,
                                   List<String> skills) {
        return identity.register(new RegisterCommand(login + "@escambo.local", DEMO_PASSWORD, name, null,
                neighborhood, skills)).member().id();
    }
}
