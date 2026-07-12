package com.arivoliacademy.orchestration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.session")
public class SessionProperties {

    /**
     * Idle timeout for browser session cookies. Activity extends the session.
     * Local default is 2m via application-local.yml; production/cloud profiles use 1h.
     */
    private Duration idleTimeout = Duration.ofMinutes(2);

    /**
     * Must be {@code __session} when the API is reached via Firebase Hosting rewrites —
     * Hosting strips every other request cookie before Cloud Run.
     */
    private String cookieName = "__session";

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

    public String getCookieName() {
        return cookieName;
    }

    public void setCookieName(String cookieName) {
        this.cookieName = cookieName;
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
