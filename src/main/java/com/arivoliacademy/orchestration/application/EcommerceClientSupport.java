package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.orchestration.client.EcommerceServiceClient;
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
import com.arivoliacademy.orchestration.config.OrchestrationDebugProperties;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EcommerceClientSupport {

    private static final Logger log = LoggerFactory.getLogger(EcommerceClientSupport.class);
    private static final String SERVICE_NAME = "Ecommerce service";

    private final EcommerceServiceClient ecommerceServiceClient;
    private final OrchestrationDebugProperties debugProperties;

    public ProductPageClientResponse listAdminProducts(
            String authorization,
            int page,
            int size,
            String sort,
            String direction,
            String search,
            String status,
            String categoryId,
            String tenantId
    ) {
        logDebugCall("listAdminProducts");
        return requireData(ecommerceServiceClient.listAdminProducts(
                authorization, page, size, sort, direction, search, status, categoryId, tenantId
        ));
    }

    public ProductClientResponse createProduct(String authorization, SaveProductClientRequest request) {
        logDebugCall("createProduct");
        return requireData(ecommerceServiceClient.createProduct(authorization, request));
    }

    public ProductClientResponse getAdminProduct(String authorization, String productId) {
        logDebugCall("getAdminProduct");
        return requireData(ecommerceServiceClient.getAdminProduct(authorization, productId));
    }

    public ProductClientResponse updateProduct(String authorization, String productId, SaveProductClientRequest request) {
        logDebugCall("updateProduct");
        return requireData(ecommerceServiceClient.updateProduct(authorization, productId, request));
    }

    public ProductClientResponse activateProduct(String authorization, String productId) {
        logDebugCall("activateProduct");
        return requireData(ecommerceServiceClient.activateProduct(authorization, productId));
    }

    public ProductClientResponse deactivateProduct(String authorization, String productId) {
        logDebugCall("deactivateProduct");
        return requireData(ecommerceServiceClient.deactivateProduct(authorization, productId));
    }

    public List<ItemClientResponse> listProductItems(String authorization, String productId) {
        logDebugCall("listProductItems");
        return requireData(ecommerceServiceClient.listProductItems(authorization, productId));
    }

    public ItemClientResponse createItem(String authorization, String productId, SaveItemClientRequest request) {
        logDebugCall("createItem");
        return requireData(ecommerceServiceClient.createItem(authorization, productId, request));
    }

    public ItemClientResponse updateItem(String authorization, String itemId, SaveItemClientRequest request) {
        logDebugCall("updateItem");
        return requireData(ecommerceServiceClient.updateItem(authorization, itemId, request));
    }

    public ItemClientResponse activateItem(String authorization, String itemId) {
        logDebugCall("activateItem");
        return requireData(ecommerceServiceClient.activateItem(authorization, itemId));
    }

    public ItemClientResponse deactivateItem(String authorization, String itemId) {
        logDebugCall("deactivateItem");
        return requireData(ecommerceServiceClient.deactivateItem(authorization, itemId));
    }

    public PageResponse<CategoryClientResponse> listCategories(
            String authorization, String tenantId, String search, String status, String parentId, String sort, int page, int size
    ) {
        logDebugCall("listCategories");
        return requireData(ecommerceServiceClient.listCategories(
                authorization, tenantId, search, status, parentId, sort, page, size
        ));
    }

    public List<CategoryClientResponse> getCategoryTree(String authorization, String tenantId, String status) {
        logDebugCall("getCategoryTree");
        return requireData(ecommerceServiceClient.getCategoryTree(authorization, tenantId, status));
    }

    public CategoryClientResponse getCategory(String authorization, String categoryId) {
        logDebugCall("getCategory");
        return requireData(ecommerceServiceClient.getCategory(authorization, categoryId));
    }

    public CategoryClientResponse createCategory(String authorization, SaveCategoryClientRequest request) {
        logDebugCall("createCategory");
        return requireData(ecommerceServiceClient.createCategory(authorization, request));
    }

    public CategoryClientResponse updateCategory(String authorization, String categoryId, SaveCategoryClientRequest request) {
        logDebugCall("updateCategory");
        return requireData(ecommerceServiceClient.updateCategory(authorization, categoryId, request));
    }

    public CategoryClientResponse activateCategory(String authorization, String categoryId) {
        logDebugCall("activateCategory");
        return requireData(ecommerceServiceClient.activateCategory(authorization, categoryId));
    }

    public CategoryClientResponse deactivateCategory(String authorization, String categoryId) {
        logDebugCall("deactivateCategory");
        return requireData(ecommerceServiceClient.deactivateCategory(authorization, categoryId));
    }

    public void deleteCategory(String authorization, String categoryId) {
        logDebugCall("deleteCategory");
        requireSuccess(ecommerceServiceClient.deleteCategory(authorization, categoryId));
    }

    public List<CategoryClientResponse> reorderCategories(String authorization, List<ReorderCategoryClientItem> items) {
        logDebugCall("reorderCategories");
        return requireData(ecommerceServiceClient.reorderCategories(authorization, items));
    }

    public StoreClientResponse enableStore(String authorization, EnableStoreClientRequest request) {
        logDebugCall("enableStore");
        return requireData(ecommerceServiceClient.enableStore(authorization, request));
    }

    public PageResponse<StoreClientResponse> listStores(
            String authorization, String status, String search, int page, int size
    ) {
        logDebugCall("listStores");
        return requireData(ecommerceServiceClient.listStores(authorization, status, search, page, size));
    }

    public StoreClientResponse getCurrentStore(String authorization) {
        logDebugCall("getCurrentStore");
        return requireData(ecommerceServiceClient.getCurrentStore(authorization));
    }

    public StoreClientResponse getStore(String authorization, String storeId) {
        logDebugCall("getStore");
        return requireData(ecommerceServiceClient.getStore(authorization, storeId));
    }

    public StoreClientResponse updateStore(String authorization, String storeId, UpdateStoreClientRequest request) {
        logDebugCall("updateStore");
        return requireData(ecommerceServiceClient.updateStore(authorization, storeId, request));
    }

    public StoreClientResponse openStore(String authorization, String storeId) {
        logDebugCall("openStore");
        return requireData(ecommerceServiceClient.openStore(authorization, storeId));
    }

    public StoreClientResponse closeStore(String authorization, String storeId) {
        logDebugCall("closeStore");
        return requireData(ecommerceServiceClient.closeStore(authorization, storeId));
    }

    public PageResponse<StoreItemClientResponse> listStoreItems(
            String authorization, String storeId, String search, String categoryId, Boolean listed, int page, int size) {
        logDebugCall("listStoreItems");
        return requireData(ecommerceServiceClient.listStoreItems(
                authorization, storeId, search, categoryId, listed, page, size));
    }

    public StoreItemClientResponse saveStoreItem(
            String authorization, String storeId, String itemId, SaveStoreItemClientRequest request) {
        logDebugCall("saveStoreItem");
        return requireData(ecommerceServiceClient.saveStoreItem(authorization, storeId, itemId, request));
    }

    public List<StoreItemClientResponse> saveStoreItems(
            String authorization, String storeId, BulkSaveStoreItemsClientRequest request) {
        logDebugCall("saveStoreItems");
        return requireData(ecommerceServiceClient.saveStoreItems(authorization, storeId, request));
    }

    public List<ProductClientResponse> listStorefrontProducts(String authorization) {
        return requireData(ecommerceServiceClient.listStorefrontProducts(authorization));
    }

    public ProductClientResponse getStorefrontProduct(String authorization, String productId) {
        return requireData(ecommerceServiceClient.getStorefrontProduct(authorization, productId));
    }

    private <T> T requireData(ApiResponse<T> response) {
        if (response == null || !response.success() || response.data() == null) {
            throw new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
        return response.data();
    }

    private void requireSuccess(ApiResponse<?> response) {
        if (response == null || !response.success()) {
            throw new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
    }

    public RuntimeException mapFeignException(FeignException ex) {
        if (ex.status() <= 0 || ex.status() == 503 || ex.status() == 502 || ex.status() == 504) {
            return new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
        throw ex;
    }

    private void logDebugCall(String operation) {
        if (debugProperties.isDownstream()) {
            log.debug("Calling ecommerce service: {}", operation);
        }
    }
}
