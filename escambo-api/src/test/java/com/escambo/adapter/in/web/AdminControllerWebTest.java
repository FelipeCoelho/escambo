package com.escambo.adapter.in.web;

import com.escambo.adapter.in.web.admin.AdminController;
import com.escambo.application.port.in.AdminUseCase;
import com.escambo.application.port.in.AdminUseCase.LedgerHealth;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.domain.coin.Cu;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
class AdminControllerWebTest extends WebSliceTestSupport {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AdminUseCase admin;

    @MockitoBean
    private IdentityUseCase identity;

    @Test
    void membroComumNaoAcessaAdministracao() throws Exception {
        mvc.perform(get("/api/v1/admin/ledger/health").with(jwt().jwt(token -> token.subject("maria"))
                        .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminVeAuditoriaDoLivroRazao() throws Exception {
        given(admin.ledgerHealth()).willReturn(new LedgerHealth(Cu.ZERO, 4, 5, 0, true));

        mvc.perform(get("/api/v1/admin/ledger/health").with(jwt().jwt(token -> token.subject("adm"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balanced").value(true))
                .andExpect(jsonPath("$.entries").value(4));
    }
}
