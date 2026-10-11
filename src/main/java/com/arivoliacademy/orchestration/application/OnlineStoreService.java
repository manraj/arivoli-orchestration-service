package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.orchestration.client.dto.ecommerce.EnableStoreClientRequest;
import com.arivoliacademy.orchestration.client.dto.ecommerce.StoreClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.TenantConfigurationClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppEnableOnlineStoreRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OnlineStoreService {

    private static final String ACTIVE_STATUS = "ACTIVE";
    private static final String ONLINE_STORE_CAPABILITY = "ONLINE_STORE";

    private final OrganizationClientSupport organizationClientSupport;
    private final EcommerceClientSupport ecommerceClientSupport;

    /**
     * A store is an organization whose type has the ONLINE_STORE capability (D-10). Organization-service is the source
     * of truth for the tenant and type, and its scope checks also confirm the caller can see the organization before
     * ecommerce is asked to enable it.
     */
    public StoreClientResponse enableOnlineStore(String authorization, AppEnableOnlineStoreRequest request) {
        OrganizationClientResponse organization = organizationClientSupport.getOrganization(
                authorization, request.organizationId(), null
        );
        if (!ACTIVE_STATUS.equalsIgnoreCase(organization.getStatus())) {
            throw new BadRequestException(
                    "Only ACTIVE organizations can be enabled as online stores. Current status: " + organization.getStatus(),
                    "STORE_ORGANIZATION_INACTIVE"
            );
        }
        requireOnlineStoreCapability(authorization, organization);
        String displayName = StringUtils.hasText(request.displayName())
                ? request.displayName().trim()
                : StringUtils.hasText(organization.getDisplayName()) ? organization.getDisplayName() : organization.getName();
        return ecommerceClientSupport.enableStore(authorization, new EnableStoreClientRequest(
                organization.getId(),
                organization.getTenantId(),
                request.slug(),
                displayName,
                request.phone(),
                request.email(),
                request.minOrderAmount(),
                request.deliveryFee(),
                request.codEnabled()
        ));
    }

    private void requireOnlineStoreCapability(String authorization, OrganizationClientResponse organization) {
        TenantConfigurationClientResponse configuration = organizationClientSupport.getTenantConfiguration(
                authorization, organization.getTenantId()
        );
        boolean onlineStore = configuration.getTypes().stream()
                .filter(type -> type.getTypeCode().equals(organization.getType()))
                .anyMatch(type -> type.getCapabilities().contains(ONLINE_STORE_CAPABILITY));
        if (!onlineStore) {
            throw new BadRequestException(
                    "Organization type " + organization.getType() + " cannot run an online store.",
                    "STORE_TYPE_NOT_SUPPORTED"
            );
        }
    }
}
