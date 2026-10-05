package com.arivoliacademy.orchestration.client;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.BulkSaveStoreItemsClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.CategoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.EnableStoreClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ItemClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductPageClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ReorderCategoryClientItem;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveCategoryClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveItemClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveProductClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveStoreItemClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.StoreClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.StoreItemClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.UpdateStoreClientRequest;
import com.arivoliacademy.orchestration.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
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
            @RequestParam(value = "categoryId", required = false) String categoryId,
            @RequestParam(value = "tenantId", required = false) String tenantId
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

    @GetMapping("/api/ecommerce/v1/admin/products/{productId}/items")
    ApiResponse<List<ItemClientResponse>> listProductItems(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("productId") String productId
    );

    @PostMapping("/api/ecommerce/v1/admin/products/{productId}/items")
    ApiResponse<ItemClientResponse> createItem(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("productId") String productId,
            @RequestBody SaveItemClientRequest request
    );

    @PutMapping("/api/ecommerce/v1/admin/items/{itemId}")
    ApiResponse<ItemClientResponse> updateItem(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("itemId") String itemId,
            @RequestBody SaveItemClientRequest request
    );

    @PatchMapping("/api/ecommerce/v1/admin/items/{itemId}/activate")
    ApiResponse<ItemClientResponse> activateItem(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("itemId") String itemId
    );

    @PatchMapping("/api/ecommerce/v1/admin/items/{itemId}/deactivate")
    ApiResponse<ItemClientResponse> deactivateItem(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("itemId") String itemId
    );

    @GetMapping("/api/ecommerce/v1/admin/categories")
    ApiResponse<PageResponse<CategoryClientResponse>> listCategories(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "parentId", required = false) String parentId,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @GetMapping("/api/ecommerce/v1/admin/categories/tree")
    ApiResponse<List<CategoryClientResponse>> getCategoryTree(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam(value = "status", required = false) String status
    );

    @GetMapping("/api/ecommerce/v1/admin/categories/{categoryId}")
    ApiResponse<CategoryClientResponse> getCategory(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("categoryId") String categoryId
    );

    @PostMapping("/api/ecommerce/v1/admin/categories")
    ApiResponse<CategoryClientResponse> createCategory(
            @RequestHeader("Authorization") String authorization,
            @RequestBody SaveCategoryClientRequest request
    );

    @PutMapping("/api/ecommerce/v1/admin/categories/{categoryId}")
    ApiResponse<CategoryClientResponse> updateCategory(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("categoryId") String categoryId,
            @RequestBody SaveCategoryClientRequest request
    );

    @PatchMapping("/api/ecommerce/v1/admin/categories/{categoryId}/activate")
    ApiResponse<CategoryClientResponse> activateCategory(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("categoryId") String categoryId
    );

    @PatchMapping("/api/ecommerce/v1/admin/categories/{categoryId}/deactivate")
    ApiResponse<CategoryClientResponse> deactivateCategory(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("categoryId") String categoryId
    );

    @DeleteMapping("/api/ecommerce/v1/admin/categories/{categoryId}")
    ApiResponse<Void> deleteCategory(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("categoryId") String categoryId
    );

    @PatchMapping("/api/ecommerce/v1/admin/categories/reorder")
    ApiResponse<List<CategoryClientResponse>> reorderCategories(
            @RequestHeader("Authorization") String authorization,
            @RequestBody List<ReorderCategoryClientItem> items
    );

    @PostMapping("/api/ecommerce/v1/admin/stores")
    ApiResponse<StoreClientResponse> enableStore(
            @RequestHeader("Authorization") String authorization,
            @RequestBody EnableStoreClientRequest request
    );

    @GetMapping("/api/ecommerce/v1/admin/stores")
    ApiResponse<PageResponse<StoreClientResponse>> listStores(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @GetMapping("/api/ecommerce/v1/admin/stores/current")
    ApiResponse<StoreClientResponse> getCurrentStore(
            @RequestHeader("Authorization") String authorization
    );

    @GetMapping("/api/ecommerce/v1/admin/stores/{storeId}")
    ApiResponse<StoreClientResponse> getStore(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("storeId") String storeId
    );

    @PutMapping("/api/ecommerce/v1/admin/stores/{storeId}")
    ApiResponse<StoreClientResponse> updateStore(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("storeId") String storeId,
            @RequestBody UpdateStoreClientRequest request
    );

    @PatchMapping("/api/ecommerce/v1/admin/stores/{storeId}/open")
    ApiResponse<StoreClientResponse> openStore(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("storeId") String storeId
    );

    @PatchMapping("/api/ecommerce/v1/admin/stores/{storeId}/close")
    ApiResponse<StoreClientResponse> closeStore(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("storeId") String storeId
    );

    @GetMapping("/api/ecommerce/v1/admin/stores/{storeId}/items")
    ApiResponse<PageResponse<StoreItemClientResponse>> listStoreItems(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("storeId") String storeId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "categoryId", required = false) String categoryId,
            @RequestParam(value = "listed", required = false) Boolean listed,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PutMapping("/api/ecommerce/v1/admin/stores/{storeId}/items/{itemId}")
    ApiResponse<StoreItemClientResponse> saveStoreItem(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("storeId") String storeId,
            @PathVariable("itemId") String itemId,
            @RequestBody SaveStoreItemClientRequest request
    );

    @PutMapping("/api/ecommerce/v1/admin/stores/{storeId}/items")
    ApiResponse<List<StoreItemClientResponse>> saveStoreItems(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("storeId") String storeId,
            @RequestBody BulkSaveStoreItemsClientRequest request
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
