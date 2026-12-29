package com._GTSS.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "porting")
public class PortingProperties {

    private Duration timeout = Duration.ofMinutes(2);
    private Duration cancelInterval = Duration.ofSeconds(10);

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public Duration getCancelInterval() {
        return cancelInterval;
    }

    public void setCancelInterval(Duration cancelInterval) {
        this.cancelInterval = cancelInterval;
    }
}