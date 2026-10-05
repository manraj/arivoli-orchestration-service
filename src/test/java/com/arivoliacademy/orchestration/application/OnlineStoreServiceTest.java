package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.orchestration.client.dto.ecommerce.EnableStoreClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationUnitClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppEnableOnlineStoreRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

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
    void enableUsesTenantAndOrganizationFromUnitAndDefaultsDisplayName() {
        when(organizationClientSupport.getOrganizationUnit(AUTH, "unit-1")).thenReturn(unit("ACTIVE"));

        service.enableOnlineStore(AUTH, request(null));

        ArgumentCaptor<EnableStoreClientRequest> captor = ArgumentCaptor.forClass(EnableStoreClientRequest.class);
        verify(ecommerceClientSupport).enableStore(anyString(), captor.capture());
        EnableStoreClientRequest sent = captor.getValue();
        assertThat(sent.storeId()).isEqualTo("unit-1");
        assertThat(sent.tenantId()).isEqualTo("tenant-1");
        assertThat(sent.organizationId()).isEqualTo("org-1");
        assertThat(sent.displayName()).isEqualTo("Main Store");
    }

    @Test
    void enableRejectsInactiveUnit() {
        when(organizationClientSupport.getOrganizationUnit(AUTH, "unit-1")).thenReturn(unit("INACTIVE"));

        assertThatThrownBy(() -> service.enableOnlineStore(AUTH, request("Sri Raja")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("ACTIVE");
        verify(ecommerceClientSupport, never()).enableStore(anyString(), any());
    }

    private static OrganizationUnitClientResponse unit(String status) {
        return OrganizationUnitClientResponse.builder()
                .id("unit-1")
                .tenantId("tenant-1")
                .organizationId("org-1")
                .name("Main Store")
                .status(status)
                .build();
    }

    private static AppEnableOnlineStoreRequest request(String displayName) {
        return new AppEnableOnlineStoreRequest("unit-1", null, displayName, null, null, null, null, null);
    }
}
