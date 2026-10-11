package com.arivoliacademy.orchestration.config;

import com.arivoliacademy.maan.security.context.CurrentUserContext;
import com.arivoliacademy.maan.security.model.AuthenticatedUser;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.TenantApplicationGate;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Refuses ecommerce admin calls for tenants without the ECOMMERCE application. The tenant is the session's; a
 * platform-level super admin is checked only when naming a tenant, since they otherwise act across tenants.
 */
@Component
public class EcommerceApplicationInterceptor implements HandlerInterceptor {

    private final TenantApplicationGate tenantApplicationGate;
    private final AuthorizationSupport authorizationSupport;

    /**
     * The gate is injected lazily: interceptors are built while Spring MVC is being configured, and creating the
     * gate there would create its Feign client, whose child context cannot start while MVC beans are in creation.
     */
    public EcommerceApplicationInterceptor(
            @Lazy TenantApplicationGate tenantApplicationGate,
            AuthorizationSupport authorizationSupport
    ) {
        this.tenantApplicationGate = tenantApplicationGate;
        this.authorizationSupport = authorizationSupport;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        AuthenticatedUser user = CurrentUserContext.get();
        if (user == null || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String tenantId = StringUtils.hasText(user.tenantId())
                ? user.tenantId()
                : user.hasRole(PlatformRoles.SUPER_ADMIN) ? request.getParameter("tenantId") : null;
        if (!StringUtils.hasText(tenantId)) {
            return true;
        }
        tenantApplicationGate.requireEnabled(
                authorizationSupport.requireAuthorization(request),
                tenantId,
                TenantApplicationGate.ECOMMERCE,
                "Ecommerce"
        );
        return true;
    }
}
