package com.arivoliacademy.orchestration.config;

import com.arivoliacademy.maan.core.exception.ForbiddenException;
import com.arivoliacademy.maan.security.context.CurrentUserContext;
import com.arivoliacademy.maan.security.model.AuthenticatedUser;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.OrganizationClientSupport;
import com.arivoliacademy.orchestration.application.TenantApplicationGate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EcommerceApplicationInterceptorTest {

    private static final String AUTH = "Bearer token";

    private final OrganizationClientSupport organizationClientSupport = mock(OrganizationClientSupport.class);
    private final AuthorizationSupport authorizationSupport = mock(AuthorizationSupport.class);
    private final EcommerceApplicationInterceptor interceptor = new EcommerceApplicationInterceptor(
            new TenantApplicationGate(organizationClientSupport), authorizationSupport);

    @AfterEach
    void clearUser() {
        CurrentUserContext.clear();
    }

    @Test
    void refusesTenantWithoutEcommerce() {
        signIn("ECOM_ADMIN", "tenant-a");
        when(authorizationSupport.requireAuthorization(any())).thenReturn(AUTH);
        when(organizationClientSupport.listEnabledApplicationCodes(AUTH, "tenant-a")).thenReturn(List.of("EDUCATION"));

        assertThatThrownBy(() -> interceptor.preHandle(request(null), new MockHttpServletResponse(), new Object()))
                .isInstanceOfSatisfying(ForbiddenException.class, ex ->
                        assertThat(ex.getErrorCode()).isEqualTo(TenantApplicationGate.APPLICATION_DISABLED));
    }

    @Test
    void allowsTenantWithEcommerce() {
        signIn("ECOM_ADMIN", "tenant-a");
        when(authorizationSupport.requireAuthorization(any())).thenReturn(AUTH);
        when(organizationClientSupport.listEnabledApplicationCodes(AUTH, "tenant-a")).thenReturn(List.of("ECOMMERCE"));

        assertThat(interceptor.preHandle(request(null), new MockHttpServletResponse(), new Object())).isTrue();
    }

    @Test
    void platformSuperAdminIsCheckedOnlyForANamedTenant() {
        signIn("SUPER_ADMIN", null);
        when(authorizationSupport.requireAuthorization(any())).thenReturn(AUTH);
        when(organizationClientSupport.listEnabledApplicationCodes(AUTH, "tenant-b")).thenReturn(List.of());

        assertThat(interceptor.preHandle(request(null), new MockHttpServletResponse(), new Object())).isTrue();
        verify(organizationClientSupport, never()).listEnabledApplicationCodes(anyString(), anyString());

        assertThatThrownBy(() -> interceptor.preHandle(request("tenant-b"), new MockHttpServletResponse(), new Object()))
                .isInstanceOf(ForbiddenException.class);
    }

    private static void signIn(String role, String tenantId) {
        CurrentUserContext.set(new AuthenticatedUser(
                "user-1", "user", "user@example.com", "User", Set.of(role), Set.of(),
                tenantId, null, null, null, null));
    }

    private static MockHttpServletRequest request(String tenantIdParam) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/app-api/admin/ecommerce/v1/products");
        Optional.ofNullable(tenantIdParam).ifPresent(id -> request.setParameter("tenantId", id));
        return request;
    }
}
