package com.escambo.adapter.in.web;

import com.escambo.adapter.in.web.trade.TradeController;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.TradeUseCase;
import com.escambo.domain.shared.BusinessRuleException;
import com.escambo.domain.shared.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TradeController.class)
class TradeControllerWebTest extends WebSliceTestSupport {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TradeUseCase trades;

    @MockitoBean
    private IdentityUseCase identity;

    private static RequestPostProcessor member(String id) {
        return jwt().jwt(token -> token.subject(id)).authorities(new SimpleGrantedAuthority("ROLE_MEMBER"));
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mvc.perform(get("/api/v1/trades/t-1")).andExpect(status().isUnauthorized());
    }

    @Test
    void naoParticipanteRecebe404() throws Exception {
        given(trades.get("ana", "t-1")).willThrow(new ResourceNotFoundException("Troca"));

        mvc.perform(get("/api/v1/trades/t-1").with(member("ana")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Troca não encontrado(a)"));
    }

    @Test
    void limiteExcedidoRetorna422ComMensagem() throws Exception {
        given(trades.contract("maria", "o-1"))
                .willThrow(new BusinessRuleException("Saldo insuficiente: a compra ultrapassaria o seu limite de crédito"));

        mvc.perform(post("/api/v1/trades").with(member("maria")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"offerId\":\"o-1\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.message").value("Saldo insuficiente: a compra ultrapassaria o seu limite de crédito"));
    }

    @Test
    void avaliacaoForaDaEscalaRetorna400() throws Exception {
        mvc.perform(post("/api/v1/trades/t-1/reviews").with(member("maria")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("rating"));
    }

    @Test
    void metodoNaoSuportadoRetorna405() throws Exception {
        mvc.perform(put("/api/v1/trades").with(member("maria"))).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void preflightDoPortalEDoFlutterWebSaoPermitidos() throws Exception {
        mvc.perform(options("/api/v1/trades").header(HttpHeaders.ORIGIN, "http://localhost:5200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5200"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @Test
    void origemDesconhecidaEBloqueada() throws Exception {
        mvc.perform(options("/api/v1/trades").header(HttpHeaders.ORIGIN, "https://evil.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }
}
