package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.EcommerceServiceClient;
import com.arivoliacademy.orchestration.client.dto.ecommerce.CategoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ProductPageClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveProductClientRequest;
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
            String categoryId
    ) {
        logDebugCall("listAdminProducts");
        return requireData(ecommerceServiceClient.listAdminProducts(
                authorization, page, size, sort, direction, search, status, categoryId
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

    public List<CategoryClientResponse> listCategories(String authorization) {
        logDebugCall("listCategories");
        return requireData(ecommerceServiceClient.listCategories(authorization));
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
