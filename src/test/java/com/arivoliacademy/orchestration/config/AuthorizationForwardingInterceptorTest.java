package com.arivoliacademy.orchestration.config;

import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;

class AuthorizationForwardingInterceptorTest {

    private final FeignClientConfiguration configuration = new FeignClientConfiguration();

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void forwardsAuthorizationHeaderFromIncomingRequest() {
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        servletRequest.addHeader("Authorization", "Bearer forwarded-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(servletRequest));

        RequestTemplate template = new RequestTemplate();
        configuration.authorizationForwardingInterceptor().apply(template);

        assertThat(template.headers().get("Authorization")).containsExactly("Bearer forwarded-token");
    }

    @Test
    void doesNotOverrideExistingAuthorizationHeader() {
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        servletRequest.addHeader("Authorization", "Bearer incoming-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(servletRequest));

        RequestTemplate template = new RequestTemplate();
        template.header("Authorization", "Bearer explicit-token");
        configuration.authorizationForwardingInterceptor().apply(template);

        assertThat(template.headers().get("Authorization")).containsExactly("Bearer explicit-token");
    }
}
