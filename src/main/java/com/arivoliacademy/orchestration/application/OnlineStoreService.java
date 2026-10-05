package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.orchestration.client.dto.ecommerce.EnableStoreClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.StoreClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationUnitClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppEnableOnlineStoreRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OnlineStoreService {

    private static final String ACTIVE_UNIT_STATUS = "ACTIVE";

    private final OrganizationClientSupport organizationClientSupport;
    private final EcommerceClientSupport ecommerceClientSupport;

    /**
     * Organization-service is the source of truth for the store's tenant and organization, and its
     * scope checks also confirm the caller can see the unit before ecommerce is asked to enable it.
     */
    public StoreClientResponse enableOnlineStore(String authorization, AppEnableOnlineStoreRequest request) {
        OrganizationUnitClientResponse unit = organizationClientSupport.getOrganizationUnit(
                authorization, request.organizationUnitId()
        );
        if (!ACTIVE_UNIT_STATUS.equalsIgnoreCase(unit.getStatus())) {
            throw new BadRequestException(
                    "Only ACTIVE organization units can be enabled as online stores. Current status: " + unit.getStatus(),
                    "STORE_UNIT_INACTIVE"
            );
        }
        String displayName = StringUtils.hasText(request.displayName()) ? request.displayName().trim() : unit.getName();
        return ecommerceClientSupport.enableStore(authorization, new EnableStoreClientRequest(
                unit.getId(),
                unit.getTenantId(),
                unit.getOrganizationId(),
                request.slug(),
                displayName,
                request.phone(),
                request.email(),
                request.minOrderAmount(),
                request.deliveryFee(),
                request.codEnabled()
        ));
    }
}
