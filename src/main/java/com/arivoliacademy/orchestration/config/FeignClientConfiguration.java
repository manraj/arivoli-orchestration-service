package com.arivoliacademy.orchestration.config;

import com.arivoliacademy.orchestration.client.decoder.OrchestrationFeignErrorDecoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class FeignClientConfiguration {

    @Bean
    public RequestInterceptor authorizationForwardingInterceptor() {
        return template -> {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            String authorization = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (authorization != null && !authorization.isBlank()
                    && !template.headers().containsKey(HttpHeaders.AUTHORIZATION)) {
                template.header(HttpHeaders.AUTHORIZATION, authorization);
            }
        };
    }

    @Bean
    public ErrorDecoder orchestrationFeignErrorDecoder(ObjectMapper objectMapper) {
        return new OrchestrationFeignErrorDecoder(objectMapper);
    }
}
