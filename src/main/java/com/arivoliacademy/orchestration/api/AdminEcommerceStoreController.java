package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.EcommerceClientSupport;
import com.arivoliacademy.orchestration.application.OnlineStoreService;
import com.arivoliacademy.orchestration.client.dto.ecommerce.BulkSaveStoreItemsClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveStoreItemClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.StoreClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.StoreItemClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.UpdateStoreClientRequest;
import com.arivoliacademy.orchestration.dto.request.AppEnableOnlineStoreRequest;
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
@RequestMapping("/admin/ecommerce/v1/stores")
@RequiredArgsConstructor
public class AdminEcommerceStoreController {

    private final OnlineStoreService onlineStoreService;
    private final EcommerceClientSupport ecommerceClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @PostMapping
    public ResponseEntity<ApiResponse<StoreClientResponse>> enableStore(
            HttpServletRequest request,
            @Valid @RequestBody AppEnableOnlineStoreRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(onlineStoreService.enableOnlineStore(authorization, body));
    }

    @GetMapping
    public ApiResponse<PageResponse<StoreClientResponse>> listStores(
            HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.listStores(authorization, status, search, page, size));
    }

    @GetMapping("/current")
    public ApiResponse<StoreClientResponse> getCurrentStore(HttpServletRequest request) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.getCurrentStore(authorization));
    }

    @GetMapping("/{storeId}")
    public ApiResponse<StoreClientResponse> getStore(HttpServletRequest request, @PathVariable String storeId) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.getStore(authorization, storeId));
    }

    @PutMapping("/{storeId}")
    public ApiResponse<StoreClientResponse> updateStore(
            HttpServletRequest request,
            @PathVariable String storeId,
            @RequestBody UpdateStoreClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.updateStore(authorization, storeId, body));
    }

    @PatchMapping("/{storeId}/open")
    public ApiResponse<StoreClientResponse> openStore(HttpServletRequest request, @PathVariable String storeId) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.openStore(authorization, storeId));
    }

    @PatchMapping("/{storeId}/close")
    public ApiResponse<StoreClientResponse> closeStore(HttpServletRequest request, @PathVariable String storeId) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.closeStore(authorization, storeId));
    }

    @GetMapping("/{storeId}/items")
    public ApiResponse<PageResponse<StoreItemClientResponse>> listStoreItems(
            HttpServletRequest request,
            @PathVariable String storeId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Boolean listed,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.listStoreItems(
                authorization, storeId, search, categoryId, listed, page, size));
    }

    @PutMapping("/{storeId}/items/{itemId}")
    public ApiResponse<StoreItemClientResponse> saveStoreItem(
            HttpServletRequest request,
            @PathVariable String storeId,
            @PathVariable String itemId,
            @RequestBody SaveStoreItemClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.saveStoreItem(authorization, storeId, itemId, body));
    }

    @PutMapping("/{storeId}/items")
    public ApiResponse<List<StoreItemClientResponse>> saveStoreItems(
            HttpServletRequest request,
            @PathVariable String storeId,
            @RequestBody BulkSaveStoreItemsClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.saveStoreItems(authorization, storeId, body));
    }
}
