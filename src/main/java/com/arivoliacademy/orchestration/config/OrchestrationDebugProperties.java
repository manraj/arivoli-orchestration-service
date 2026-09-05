package com.arivoliacademy.orchestration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Opt-in diagnostics for troubleshooting downstream and auth issues.
 * Set {@code APP_DEBUG_DOWNSTREAM=true} (or {@code app.debug.downstream=true}) during investigations only.
 */
@ConfigurationProperties(prefix = "app.debug")
public class OrchestrationDebugProperties {

    private boolean downstream = false;

    public boolean isDownstream() {
        return downstream;
    }

    public void setDownstream(boolean downstream) {
        this.downstream = downstream;
    }
}
