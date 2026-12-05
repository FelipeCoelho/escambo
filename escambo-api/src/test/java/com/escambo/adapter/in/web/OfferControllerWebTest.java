package com.escambo.adapter.in.web;

import com.escambo.adapter.in.web.offer.OfferController;
import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.OfferUseCase;
import com.escambo.application.port.in.WalletUseCase;
import com.escambo.application.port.in.WalletUseCase.EconomyRules;
import com.escambo.domain.coin.CreditPolicy;
import com.escambo.domain.offer.Categories;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OfferController.class)
class OfferControllerWebTest extends WebSliceTestSupport {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OfferUseCase offers;

    @MockitoBean
    private WalletUseCase wallets;

    @MockitoBean
    private IdentityUseCase identity;

    @Test
    void regrasDaEconomiaSaoPublicasEEmNumerosSimples() throws Exception {
        given(wallets.rules()).willReturn(new EconomyRules("CU", CreditPolicy.BASE_LIMIT, CreditPolicy.TRUSTED_LIMIT,
                5, 4, CreditPolicy.SUGGESTED_HOURLY_REFERENCE, 7));

        mvc.perform(get("/api/v1/economy/rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCreditLimit").value(50.0))
                .andExpect(jsonPath("$.suggestedHourlyReference").value(10.0))
                .andExpect(jsonPath("$.autoConfirmDays").value(7));
    }

    @Test
    void categoriasSaoPublicas() throws Exception {
        given(offers.categories()).willReturn(Categories.ALL);

        mvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));
    }
}
