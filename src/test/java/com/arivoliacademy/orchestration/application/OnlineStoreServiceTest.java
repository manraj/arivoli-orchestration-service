package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.orchestration.client.dto.ecommerce.EnableStoreClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.TenantConfigurationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.TenantNodeTypeClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppEnableOnlineStoreRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OnlineStoreServiceTest {

    private static final String AUTH = "Bearer token";

    private final OrganizationClientSupport organizationClientSupport = mock(OrganizationClientSupport.class);
    private final EcommerceClientSupport ecommerceClientSupport = mock(EcommerceClientSupport.class);
    private final OnlineStoreService service = new OnlineStoreService(organizationClientSupport, ecommerceClientSupport);

    @Test
    void enableUsesOrganizationAsStoreAndDefaultsDisplayName() {
        when(organizationClientSupport.getOrganization(AUTH, "org-1", null)).thenReturn(organization("STORE", "ACTIVE"));
        when(organizationClientSupport.getTenantConfiguration(AUTH, "tenant-1")).thenReturn(groceryConfiguration());

        service.enableOnlineStore(AUTH, request(null));

        ArgumentCaptor<EnableStoreClientRequest> captor = ArgumentCaptor.forClass(EnableStoreClientRequest.class);
        verify(ecommerceClientSupport).enableStore(anyString(), captor.capture());
        EnableStoreClientRequest sent = captor.getValue();
        assertThat(sent.storeId()).isEqualTo("org-1");
        assertThat(sent.tenantId()).isEqualTo("tenant-1");
        assertThat(sent.displayName()).isEqualTo("Sri Raja Super Mart");
    }

    @Test
    void enableRejectsInactiveOrganization() {
        when(organizationClientSupport.getOrganization(AUTH, "org-1", null)).thenReturn(organization("STORE", "INACTIVE"));

        assertThatThrownBy(() -> service.enableOnlineStore(AUTH, request("Sri Raja")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("ACTIVE");
        verify(ecommerceClientSupport, never()).enableStore(anyString(), any());
    }

    @Test
    void enableRejectsTypeWithoutOnlineStoreCapability() {
        when(organizationClientSupport.getOrganization(AUTH, "org-1", null)).thenReturn(organization("COMPANY", "ACTIVE"));
        when(organizationClientSupport.getTenantConfiguration(AUTH, "tenant-1")).thenReturn(groceryConfiguration());

        assertThatThrownBy(() -> service.enableOnlineStore(AUTH, request(null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("COMPANY");
        verify(ecommerceClientSupport, never()).enableStore(anyString(), any());
    }

    private static OrganizationClientResponse organization(String type, String status) {
        return OrganizationClientResponse.builder()
                .id("org-1")
                .tenantId("tenant-1")
                .name("Sri Raja Super Mart")
                .type(type)
                .status(status)
                .build();
    }

    private static TenantConfigurationClientResponse groceryConfiguration() {
        return TenantConfigurationClientResponse.builder()
                .tenantId("tenant-1")
                .businessDomainCode("GROCERY_RETAIL")
                .types(List.of(
                        TenantNodeTypeClientResponse.builder()
                                .typeCode("STORE")
                                .level("ORGANIZATION")
                                .capabilities(List.of("ONLINE_STORE"))
                                .build(),
                        TenantNodeTypeClientResponse.builder()
                                .typeCode("COMPANY")
                                .level("ORGANIZATION")
                                .build()
                ))
                .build();
    }

    private static AppEnableOnlineStoreRequest request(String displayName) {
        return new AppEnableOnlineStoreRequest("org-1", null, displayName, null, null, null, null, null);
    }
}
