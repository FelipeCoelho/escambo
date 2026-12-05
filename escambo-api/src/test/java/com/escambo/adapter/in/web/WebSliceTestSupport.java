package com.escambo.adapter.in.web;

import com.escambo.config.SecurityConfig;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import({SecurityConfig.class, MemberNames.class})
@ActiveProfiles("test")
@TestPropertySource(properties = "escambo.cors.allowed-origins=http://localhost:4200,http://localhost:5200")
public abstract class WebSliceTestSupport {

    @MockitoBean
    protected JwtDecoder jwtDecoder;
}
