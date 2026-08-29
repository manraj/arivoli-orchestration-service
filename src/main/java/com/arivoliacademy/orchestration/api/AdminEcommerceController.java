package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.EcommerceClientSupport;
import com.arivoliacademy.orchestration.client.dto.ecommerce.CategoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductPageClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveProductClientRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/ecommerce/v1")
@RequiredArgsConstructor
public class AdminEcommerceController {

    private final EcommerceClientSupport ecommerceClientSupport;

    @GetMapping("/products")
    public ApiResponse<ProductPageClientResponse> listProducts(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String categoryId
    ) {
        return ApiResponse.success(ecommerceClientSupport.listAdminProducts(
                authorization, page, size, sort, direction, search, status, categoryId
        ));
    }

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductClientResponse>> createProduct(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody SaveProductClientRequest request
    ) {
        return ApiResponseHelper.created(ecommerceClientSupport.createProduct(authorization, request));
    }

    @GetMapping("/products/{productId}")
    public ApiResponse<ProductClientResponse> getProduct(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable String productId
    ) {
        return ApiResponse.success(ecommerceClientSupport.getAdminProduct(authorization, productId));
    }

    @PutMapping("/products/{productId}")
    public ApiResponse<ProductClientResponse> updateProduct(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable String productId,
            @Valid @RequestBody SaveProductClientRequest request
    ) {
        return ApiResponse.success(ecommerceClientSupport.updateProduct(authorization, productId, request));
    }

    @PatchMapping("/products/{productId}/activate")
    public ApiResponse<ProductClientResponse> activateProduct(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable String productId
    ) {
        return ApiResponse.success(ecommerceClientSupport.activateProduct(authorization, productId));
    }

    @PatchMapping("/products/{productId}/deactivate")
    public ApiResponse<ProductClientResponse> deactivateProduct(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable String productId
    ) {
        return ApiResponse.success(ecommerceClientSupport.deactivateProduct(authorization, productId));
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryClientResponse>> listCategories(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    ) {
        return ApiResponse.success(ecommerceClientSupport.listCategories(authorization));
    }
}
