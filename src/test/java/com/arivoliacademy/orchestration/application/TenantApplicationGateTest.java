package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.ForbiddenException;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantApplicationGateTest {

    private static final String AUTH = "Bearer token";
    private static final Instant NOW = Instant.parse("2026-10-11T06:00:00Z");

    private final OrganizationClientSupport organizationClientSupport = mock(OrganizationClientSupport.class);

    @Test
    void refusesADisabledApplicationWithItsCode() {
        TenantApplicationGate gate = gateAt(NOW);
        when(organizationClientSupport.listEnabledApplicationCodes(AUTH, "tenant-a")).thenReturn(List.of("EDUCATION"));

        assertThatThrownBy(() -> gate.requireEnabled(AUTH, "tenant-a", TenantApplicationGate.ECOMMERCE, "E-Commerce"))
                .isInstanceOfSatisfying(ForbiddenException.class, ex -> {
                    assertThat(ex.getErrorCode()).isEqualTo(TenantApplicationGate.APPLICATION_DISABLED);
                    assertThat(ex.getMessage()).startsWith("E-Commerce is not enabled");
                });
    }

    @Test
    void cachesPerTenantUntilEvictedOrExpired() {
        when(organizationClientSupport.listEnabledApplicationCodes(AUTH, "tenant-a"))
                .thenReturn(List.of("ECOMMERCE"), List.of(), List.of("ECOMMERCE"));
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(NOW, NOW, NOW, NOW.plus(TenantApplicationGate.CACHE_TTL));
        TenantApplicationGate gate = new TenantApplicationGate(organizationClientSupport, clock);

        gate.requireEnabled(AUTH, "tenant-a", TenantApplicationGate.ECOMMERCE, "E-Commerce");
        gate.requireEnabled(AUTH, "tenant-a", TenantApplicationGate.ECOMMERCE, "E-Commerce");
        verify(organizationClientSupport, times(1)).listEnabledApplicationCodes(AUTH, "tenant-a");

        gate.evict("tenant-a");
        assertThat(gate.enabledApplications(AUTH, "tenant-a")).isEmpty();

        assertThat(gate.enabledApplications(AUTH, "tenant-a")).containsExactly("ECOMMERCE");
        verify(organizationClientSupport, times(3)).listEnabledApplicationCodes(AUTH, "tenant-a");
    }

    @Test
    void sessionLookupToleratesAnUnavailableOrganizationService() {
        when(organizationClientSupport.listEnabledApplicationCodes(AUTH, "tenant-a"))
                .thenThrow(new DownstreamServiceUnavailableException("Organization service"));

        assertThat(gateAt(NOW).findEnabledApplications(AUTH, "tenant-a")).isEmpty();
    }

    private TenantApplicationGate gateAt(Instant instant) {
        return new TenantApplicationGate(organizationClientSupport, Clock.fixed(instant, ZoneOffset.UTC));
    }
}
