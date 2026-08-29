package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.application.EcommerceClientSupport;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductClientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ecommerce/v1")
@RequiredArgsConstructor
public class StorefrontEcommerceController {

    private final EcommerceClientSupport ecommerceClientSupport;

    @GetMapping("/products")
    public ApiResponse<List<ProductClientResponse>> listProducts(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        return ApiResponse.success(ecommerceClientSupport.listStorefrontProducts(authorization));
    }

    @GetMapping("/products/{productId}")
    public ApiResponse<ProductClientResponse> getProduct(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable String productId
    ) {
        return ApiResponse.success(ecommerceClientSupport.getStorefrontProduct(authorization, productId));
    }
}
