package com.arivoliacademy.orchestration.client;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.CategoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductPageClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveProductClientRequest;
import com.arivoliacademy.orchestration.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "ecommerceServiceClient",
        url = "${services.ecommerce.base-url}",
        configuration = FeignClientConfiguration.class
)
public interface EcommerceServiceClient {

    @GetMapping("/api/ecommerce/v1/admin/products")
    ApiResponse<ProductPageClientResponse> listAdminProducts(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("page") int page,
            @RequestParam("size") int size,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "direction", required = false) String direction,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "categoryId", required = false) String categoryId
    );

    @PostMapping("/api/ecommerce/v1/admin/products")
    ApiResponse<ProductClientResponse> createProduct(
            @RequestHeader("Authorization") String authorization,
            @RequestBody SaveProductClientRequest request
    );

    @GetMapping("/api/ecommerce/v1/admin/products/{productId}")
    ApiResponse<ProductClientResponse> getAdminProduct(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("productId") String productId
    );

    @PutMapping("/api/ecommerce/v1/admin/products/{productId}")
    ApiResponse<ProductClientResponse> updateProduct(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("productId") String productId,
            @RequestBody SaveProductClientRequest request
    );

    @PatchMapping("/api/ecommerce/v1/admin/products/{productId}/activate")
    ApiResponse<ProductClientResponse> activateProduct(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("productId") String productId
    );

    @PatchMapping("/api/ecommerce/v1/admin/products/{productId}/deactivate")
    ApiResponse<ProductClientResponse> deactivateProduct(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("productId") String productId
    );

    @GetMapping("/api/ecommerce/v1/admin/categories")
    ApiResponse<List<CategoryClientResponse>> listCategories(
            @RequestHeader("Authorization") String authorization
    );

    @GetMapping("/api/ecommerce/v1/products")
    ApiResponse<List<ProductClientResponse>> listStorefrontProducts(
            @RequestHeader(value = "Authorization", required = false) String authorization
    );

    @GetMapping("/api/ecommerce/v1/products/{productId}")
    ApiResponse<ProductClientResponse> getStorefrontProduct(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable("productId") String productId
    );
}
