package com.arivoliacademy.orchestration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.session")
public class SessionProperties {

    /**
     * Idle timeout for browser session cookies. Activity extends the session.
     */
    private Duration idleTimeout = Duration.ofMinutes(2);

    private String accessCookieName = "ARIVOLI_ACCESS_TOKEN";

    private String refreshCookieName = "ARIVOLI_REFRESH_TOKEN";

    private String cookiePath = "/";

    private boolean cookieSecure = false;

    private String cookieSameSite = "Lax";

    private boolean cookieHttpOnly = true;

    public Duration getIdleTimeout() {
        return idleTimeout;
    }

    public void setIdleTimeout(Duration idleTimeout) {
        this.idleTimeout = idleTimeout;
    }

    public String getAccessCookieName() {
        return accessCookieName;
    }

    public void setAccessCookieName(String accessCookieName) {
        this.accessCookieName = accessCookieName;
    }

    public String getRefreshCookieName() {
        return refreshCookieName;
    }

    public void setRefreshCookieName(String refreshCookieName) {
        this.refreshCookieName = refreshCookieName;
    }

    public String getCookiePath() {
        return cookiePath;
    }

    public void setCookiePath(String cookiePath) {
        this.cookiePath = cookiePath;
    }

    public boolean isCookieSecure() {
        return cookieSecure;
    }

    public void setCookieSecure(boolean cookieSecure) {
        this.cookieSecure = cookieSecure;
    }

    public String getCookieSameSite() {
        return cookieSameSite;
    }

    public void setCookieSameSite(String cookieSameSite) {
        this.cookieSameSite = cookieSameSite;
    }

    public boolean isCookieHttpOnly() {
        return cookieHttpOnly;
    }

    public void setCookieHttpOnly(boolean cookieHttpOnly) {
        this.cookieHttpOnly = cookieHttpOnly;
    }

    public int getIdleTimeoutSeconds() {
        long seconds = idleTimeout.getSeconds();
        return (int) Math.max(seconds, 1L);
    }
}
