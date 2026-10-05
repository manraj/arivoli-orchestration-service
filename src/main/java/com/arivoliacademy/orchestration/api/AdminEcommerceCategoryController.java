package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.EcommerceClientSupport;
import com.arivoliacademy.orchestration.client.dto.ecommerce.CategoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.ecommerce.ReorderCategoryClientItem;
import com.arivoliacademy.orchestration.client.dto.ecommerce.SaveCategoryClientRequest;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/admin/ecommerce/v1/categories")
@RequiredArgsConstructor
public class AdminEcommerceCategoryController {

    private final EcommerceClientSupport ecommerceClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @GetMapping
    public ApiResponse<PageResponse<CategoryClientResponse>> listCategories(
            HttpServletRequest request,
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String parentId,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.listCategories(
                authorization, tenantId, search, status, parentId, sort, page, size
        ));
    }

    @GetMapping("/tree")
    public ApiResponse<List<CategoryClientResponse>> getCategoryTree(
            HttpServletRequest request,
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) String status
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.getCategoryTree(authorization, tenantId, status));
    }

    @GetMapping("/{categoryId}")
    public ApiResponse<CategoryClientResponse> getCategory(
            HttpServletRequest request,
            @PathVariable String categoryId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.getCategory(authorization, categoryId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryClientResponse>> createCategory(
            HttpServletRequest request,
            @RequestBody SaveCategoryClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(ecommerceClientSupport.createCategory(authorization, body));
    }

    @PutMapping("/{categoryId}")
    public ApiResponse<CategoryClientResponse> updateCategory(
            HttpServletRequest request,
            @PathVariable String categoryId,
            @RequestBody SaveCategoryClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.updateCategory(authorization, categoryId, body));
    }

    @PatchMapping("/{categoryId}/activate")
    public ApiResponse<CategoryClientResponse> activateCategory(
            HttpServletRequest request,
            @PathVariable String categoryId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.activateCategory(authorization, categoryId));
    }

    @PatchMapping("/{categoryId}/deactivate")
    public ApiResponse<CategoryClientResponse> deactivateCategory(
            HttpServletRequest request,
            @PathVariable String categoryId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.deactivateCategory(authorization, categoryId));
    }

    @DeleteMapping("/{categoryId}")
    public ApiResponse<Void> deleteCategory(
            HttpServletRequest request,
            @PathVariable String categoryId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        ecommerceClientSupport.deleteCategory(authorization, categoryId);
        return ApiResponse.success("Category deleted", null);
    }

    @PatchMapping("/reorder")
    public ApiResponse<List<CategoryClientResponse>> reorderCategories(
            HttpServletRequest request,
            @RequestBody List<ReorderCategoryClientItem> items
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(ecommerceClientSupport.reorderCategories(authorization, items));
    }
}
