package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.EcommerceClientSupport;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ItemClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductPageClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveItemClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveProductClientRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/ecommerce/v1")
@RequiredArgsConstructor
public class AdminEcommerceController {

    private final EcommerceClientSupport ecommerceClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @GetMapping("/products")
    public ApiResponse<ProductPageClientResponse> listProducts(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String tenantId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.listAdminProducts(
                authorization, page, size, sort, direction, search, status, categoryId, tenantId
        ));
    }

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductClientResponse>> createProduct(
            HttpServletRequest request,
            @Valid @RequestBody SaveProductClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(ecommerceClientSupport.createProduct(authorization, body));
    }

    @GetMapping("/products/{productId}")
    public ApiResponse<ProductClientResponse> getProduct(
            HttpServletRequest request,
            @PathVariable String productId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.getAdminProduct(authorization, productId));
    }

    @PutMapping("/products/{productId}")
    public ApiResponse<ProductClientResponse> updateProduct(
            HttpServletRequest request,
            @PathVariable String productId,
            @Valid @RequestBody SaveProductClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.updateProduct(authorization, productId, body));
    }

    @PatchMapping("/products/{productId}/activate")
    public ApiResponse<ProductClientResponse> activateProduct(
            HttpServletRequest request,
            @PathVariable String productId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.activateProduct(authorization, productId));
    }

    @PatchMapping("/products/{productId}/deactivate")
    public ApiResponse<ProductClientResponse> deactivateProduct(
            HttpServletRequest request,
            @PathVariable String productId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.deactivateProduct(authorization, productId));
    }

    @GetMapping("/products/{productId}/items")
    public ApiResponse<List<ItemClientResponse>> listProductItems(
            HttpServletRequest request,
            @PathVariable String productId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.listProductItems(authorization, productId));
    }

    @PostMapping("/products/{productId}/items")
    public ResponseEntity<ApiResponse<ItemClientResponse>> createItem(
            HttpServletRequest request,
            @PathVariable String productId,
            @RequestBody SaveItemClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(ecommerceClientSupport.createItem(authorization, productId, body));
    }

    @PutMapping("/items/{itemId}")
    public ApiResponse<ItemClientResponse> updateItem(
            HttpServletRequest request,
            @PathVariable String itemId,
            @RequestBody SaveItemClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.updateItem(authorization, itemId, body));
    }

    @PatchMapping("/items/{itemId}/activate")
    public ApiResponse<ItemClientResponse> activateItem(
            HttpServletRequest request,
            @PathVariable String itemId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.activateItem(authorization, itemId));
    }

    @PatchMapping("/items/{itemId}/deactivate")
    public ApiResponse<ItemClientResponse> deactivateItem(
            HttpServletRequest request,
            @PathVariable String itemId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.deactivateItem(authorization, itemId));
    }
}

