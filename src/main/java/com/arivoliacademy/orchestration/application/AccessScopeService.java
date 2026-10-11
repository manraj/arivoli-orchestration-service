package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSwitchScopeClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUserScopesClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.ScopeClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryEntryClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryLookupClientRequest;
import com.arivoliacademy.orchestration.dto.request.AppSwitchScopeRequest;
import com.arivoliacademy.orchestration.dto.response.AppAccessScopeResponse;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import com.arivoliacademy.orchestration.dto.response.AppScopeOptionsResponse;
import com.arivoliacademy.orchestration.dto.response.AppUserResponse;
import com.arivoliacademy.orchestration.mapper.OrchestrationMapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Access levels (platform, tenant, organization, organization unit) for the signed-in user: which levels they hold
 * roles in, display names, and switching the session to another level.
 */
@Service
@RequiredArgsConstructor
public class AccessScopeService {

    private static final Logger log = LoggerFactory.getLogger(AccessScopeService.class);

    private final AuthClientSupport authClientSupport;
    private final OrganizationClientSupport organizationClientSupport;
    private final OrchestrationMapper orchestrationMapper;

    public AppScopeOptionsResponse listScopes(String authorization) {
        AuthUserScopesClientResponse scopes = fetchScopes(authorization);

        Map<ScopeKey, List<String>> rolesByScope = new LinkedHashMap<>();
        for (AuthUserScopesClientResponse.Assignment assignment : scopes.getAssignments()) {
            if (!PlatformRoles.USER.equals(assignment.getRoleCode())) {
                rolesByScope.computeIfAbsent(ScopeKey.of(assignment.getScope()), key -> new ArrayList<>())
                        .add(assignment.getRoleCode());
            }
        }
        if (rolesByScope.isEmpty()) {
            rolesByScope.put(ScopeKey.PLATFORM, List.of(PlatformRoles.USER));
        }

        ScopeKey active = ScopeKey.of(scopes.getActive());
        Directory directory = lookupNames(authorization,
                Stream.concat(rolesByScope.keySet().stream(), Stream.of(active)).toList());
        List<AppScopeOptionsResponse.Entry> entries = rolesByScope.entrySet().stream()
                .map(entry -> AppScopeOptionsResponse.Entry.builder()
                        .scope(directory.describe(entry.getKey()))
                        .roles(List.copyOf(entry.getValue()))
                        .build())
                .toList();
        return AppScopeOptionsResponse.builder()
                .active(directory.describe(active))
                .entries(entries)
                .build();
    }

    public AppAccessScopeResponse describeActive(String authorization, AppUserResponse identity) {
        if (identity == null) {
            return null;
        }
        ScopeKey active = new ScopeKey(identity.getTenantId(), identity.getOrganizationId(), identity.getOrganizationUnitId());
        return lookupNames(authorization, List.of(active)).describe(active);
    }

    /** Each scope with display names, in the given order; names stay null when they cannot be resolved. */
    public List<AppAccessScopeResponse> describeScopes(String authorization, List<ScopeClientResponse> scopes) {
        List<ScopeKey> keys = scopes.stream().map(ScopeKey::of).toList();
        Directory directory = lookupNames(authorization, keys);
        return keys.stream().map(directory::describe).toList();
    }

    /**
     * Fills omitted parent ids from the organization hierarchy and rejects ids that do not belong together; the auth
     * service then checks the user holds a role at or above the level.
     */
    public AppAuthResponse switchScope(String authorization, String refreshToken, AppSwitchScopeRequest request) {
        ScopeKey requested = resolveHierarchy(authorization,
                new ScopeKey(request.tenantId(), request.organizationId(), request.organizationUnitId()));
        try {
            AuthTokenClientResponse token = authClientSupport.requireData(authClientSupport.client().switchScope(
                    authorization,
                    new AuthSwitchScopeClientRequest(
                            requested.tenantId(), requested.organizationId(), requested.organizationUnitId(), refreshToken)
            ));
            return orchestrationMapper.toAppAuthResponse(token);
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    /** The place with parent ids filled from the organization hierarchy; mismatched or unknown ids are rejected. */
    public ScopeClientResponse completeScope(
            String authorization, String tenantId, String organizationId, String organizationUnitId
    ) {
        ScopeKey resolved = resolveHierarchy(authorization, new ScopeKey(tenantId, organizationId, organizationUnitId));
        return ScopeClientResponse.builder()
                .level(resolved.level())
                .tenantId(resolved.tenantId())
                .organizationId(resolved.organizationId())
                .organizationUnitId(resolved.organizationUnitId())
                .build();
    }

    private ScopeKey resolveHierarchy(String authorization, ScopeKey requested) {
        if (requested.equals(ScopeKey.PLATFORM)) {
            return requested;
        }
        Directory directory = lookup(authorization, List.of(requested));
        if (requested.organizationUnitId() != null) {
            ScopeDirectoryEntryClientResponse unit = directory.unit(requested.organizationUnitId())
                    .orElseThrow(() -> new BadRequestException("Organization unit not found"));
            return new ScopeKey(
                    matchParent(requested.tenantId(), unit.getTenantId()),
                    matchParent(requested.organizationId(), unit.getOrganizationId()),
                    unit.getId());
        }
        if (requested.organizationId() != null) {
            ScopeDirectoryEntryClientResponse organization = directory.organization(requested.organizationId())
                    .orElseThrow(() -> new BadRequestException("Organization not found"));
            return new ScopeKey(matchParent(requested.tenantId(), organization.getTenantId()), organization.getId(), null);
        }
        directory.tenant(requested.tenantId()).orElseThrow(() -> new BadRequestException("Tenant not found"));
        return requested;
    }

    private static String matchParent(String requestedId, String actualId) {
        if (requestedId != null && !requestedId.equals(actualId)) {
            throw new BadRequestException("The selected level does not belong to the given tenant or organization");
        }
        return actualId;
    }

    private AuthUserScopesClientResponse fetchScopes(String authorization) {
        try {
            return authClientSupport.requireData(authClientSupport.client().myScopes(authorization));
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    /** Names are decoration: an unavailable organization service must not break sessions or the level list. */
    private Directory lookupNames(String authorization, Collection<ScopeKey> scopes) {
        try {
            return lookup(authorization, scopes);
        } catch (RuntimeException ex) {
            log.warn("Could not resolve access level names: {}", ex.getMessage());
            return Directory.EMPTY;
        }
    }

    private Directory lookup(String authorization, Collection<ScopeKey> scopes) {
        List<String> tenantIds = distinct(scopes.stream().map(ScopeKey::tenantId));
        List<String> organizationIds = distinct(scopes.stream().map(ScopeKey::organizationId));
        List<String> unitIds = distinct(scopes.stream().map(ScopeKey::organizationUnitId));
        if (tenantIds.isEmpty() && organizationIds.isEmpty() && unitIds.isEmpty()) {
            return Directory.EMPTY;
        }
        try {
            ScopeDirectoryClientResponse response = organizationClientSupport.lookupScopeDirectory(
                    authorization, new ScopeDirectoryLookupClientRequest(tenantIds, organizationIds, unitIds));
            return new Directory(byId(response.getTenants()), byId(response.getOrganizations()),
                    byId(response.getOrganizationUnits()));
        } catch (FeignException ex) {
            throw organizationClientSupport.mapFeignException(ex);
        }
    }

    private static List<String> distinct(Stream<String> ids) {
        return ids.filter(Objects::nonNull).distinct().toList();
    }

    private static Map<String, ScopeDirectoryEntryClientResponse> byId(List<ScopeDirectoryEntryClientResponse> entries) {
        if (entries == null) {
            return Map.of();
        }
        return entries.stream().collect(Collectors.toMap(
                ScopeDirectoryEntryClientResponse::getId, Function.identity(), (first, second) -> first));
    }

    private record ScopeKey(String tenantId, String organizationId, String organizationUnitId) {

        static final ScopeKey PLATFORM = new ScopeKey(null, null, null);

        ScopeKey {
            tenantId = StringUtils.hasText(tenantId) ? tenantId.trim() : null;
            organizationId = StringUtils.hasText(organizationId) ? organizationId.trim() : null;
            organizationUnitId = StringUtils.hasText(organizationUnitId) ? organizationUnitId.trim() : null;
        }

        static ScopeKey of(ScopeClientResponse scope) {
            return scope == null
                    ? PLATFORM
                    : new ScopeKey(scope.getTenantId(), scope.getOrganizationId(), scope.getOrganizationUnitId());
        }

        String level() {
            if (organizationUnitId != null) {
                return "ORGANIZATION_UNIT";
            }
            if (organizationId != null) {
                return "ORGANIZATION";
            }
            return tenantId != null ? "TENANT" : "PLATFORM";
        }
    }

    private record Directory(
            Map<String, ScopeDirectoryEntryClientResponse> tenants,
            Map<String, ScopeDirectoryEntryClientResponse> organizations,
            Map<String, ScopeDirectoryEntryClientResponse> units
    ) {

        static final Directory EMPTY = new Directory(Map.of(), Map.of(), Map.of());

        Optional<ScopeDirectoryEntryClientResponse> tenant(String id) {
            return Optional.ofNullable(id).map(tenants::get);
        }

        Optional<ScopeDirectoryEntryClientResponse> organization(String id) {
            return Optional.ofNullable(id).map(organizations::get);
        }

        Optional<ScopeDirectoryEntryClientResponse> unit(String id) {
            return Optional.ofNullable(id).map(units::get);
        }

        AppAccessScopeResponse describe(ScopeKey scope) {
            return AppAccessScopeResponse.builder()
                    .level(scope.level())
                    .tenantId(scope.tenantId())
                    .tenantName(tenant(scope.tenantId()).map(ScopeDirectoryEntryClientResponse::getName).orElse(null))
                    .organizationId(scope.organizationId())
                    .organizationName(organization(scope.organizationId())
                            .map(ScopeDirectoryEntryClientResponse::getName).orElse(null))
                    .organizationUnitId(scope.organizationUnitId())
                    .organizationUnitName(unit(scope.organizationUnitId())
                            .map(ScopeDirectoryEntryClientResponse::getName).orElse(null))
                    .build();
        }
    }
}
