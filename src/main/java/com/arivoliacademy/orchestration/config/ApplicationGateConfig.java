package com.arivoliacademy.orchestration.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class ApplicationGateConfig implements WebMvcConfigurer {

    private final EcommerceApplicationInterceptor ecommerceApplicationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(ecommerceApplicationInterceptor).addPathPatterns("/admin/ecommerce/**");
    }
}
