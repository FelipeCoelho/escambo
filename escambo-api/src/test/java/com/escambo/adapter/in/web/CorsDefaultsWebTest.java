package com.escambo.adapter.in.web;

import com.escambo.adapter.in.web.offer.OfferController;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.OfferUseCase;
import com.escambo.application.port.in.WalletUseCase;
import com.escambo.config.SecurityConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Usa as origens padrão do application.yml (sem sobrescrever no teste): o
 * portal e o Flutter web funcionam tanto em localhost quanto em 127.0.0.1.
 */
@WebMvcTest(OfferController.class)
@Import({SecurityConfig.class, MemberNames.class})
@ActiveProfiles("test")
class CorsDefaultsWebTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private OfferUseCase offers;

    @MockitoBean
    private WalletUseCase wallets;

    @MockitoBean
    private IdentityUseCase identity;

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:4200", "http://127.0.0.1:4200", "http://localhost:5200",
            "http://127.0.0.1:5200"})
    void origensDeDesenvolvimentoSaoPermitidasPorPadrao(String origin) throws Exception {
        mvc.perform(options("/api/v1/offers")
                        .header(HttpHeaders.ORIGIN, origin)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin));
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:3000", "https://evil.example"})
    void outrasOrigensContinuamBloqueadas(String origin) throws Exception {
        mvc.perform(options("/api/v1/offers")
                        .header(HttpHeaders.ORIGIN, origin)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }
}
