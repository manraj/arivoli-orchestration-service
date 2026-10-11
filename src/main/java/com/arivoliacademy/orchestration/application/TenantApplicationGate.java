package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.ForbiddenException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which applications a tenant has enabled (D-9). Answers are cached briefly per tenant because every gated call asks;
 * changes made through orchestration evict at once, and the TTL bounds staleness across instances.
 */
@Component
public class TenantApplicationGate {

    public static final String ECOMMERCE = "ECOMMERCE";
    public static final String APPLICATION_DISABLED = "APPLICATION_DISABLED";

    static final Duration CACHE_TTL = Duration.ofSeconds(30);

    private static final Logger log = LoggerFactory.getLogger(TenantApplicationGate.class);

    private final OrganizationClientSupport organizationClientSupport;
    private final Clock clock;
    private final Map<String, CachedCodes> cache = new ConcurrentHashMap<>();

    @Autowired
    public TenantApplicationGate(OrganizationClientSupport organizationClientSupport) {
        this(organizationClientSupport, Clock.systemUTC());
    }

    TenantApplicationGate(OrganizationClientSupport organizationClientSupport, Clock clock) {
        this.organizationClientSupport = organizationClientSupport;
        this.clock = clock;
    }

    public List<String> enabledApplications(String authorization, String tenantId) {
        Instant now = clock.instant();
        CachedCodes cached = cache.get(tenantId);
        if (cached != null && now.isBefore(cached.expiresAt())) {
            return cached.codes();
        }
        List<String> codes;
        try {
            codes = List.copyOf(organizationClientSupport.listEnabledApplicationCodes(authorization, tenantId));
        } catch (FeignException ex) {
            throw organizationClientSupport.mapFeignException(ex);
        }
        cache.put(tenantId, new CachedCodes(codes, now.plus(CACHE_TTL)));
        return codes;
    }

    /** For the session: an unreachable organization service must not end it, so the list is then unknown. */
    public Optional<List<String>> findEnabledApplications(String authorization, String tenantId) {
        try {
            return Optional.of(enabledApplications(authorization, tenantId));
        } catch (RuntimeException ex) {
            log.warn("Could not resolve enabled applications for tenant {}: {}", tenantId, ex.getMessage());
            return Optional.empty();
        }
    }

    public void requireEnabled(String authorization, String tenantId, String applicationCode, String applicationName) {
        if (!enabledApplications(authorization, tenantId).contains(applicationCode)) {
            throw new ForbiddenException(
                    applicationName + " is not enabled for this tenant. Contact the platform owner.",
                    APPLICATION_DISABLED
            );
        }
    }

    public void evict(String tenantId) {
        if (tenantId != null) {
            cache.remove(tenantId);
        }
    }

    private record CachedCodes(List<String> codes, Instant expiresAt) {
    }
}
