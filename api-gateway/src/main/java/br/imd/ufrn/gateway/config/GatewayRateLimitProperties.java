package br.imd.ufrn.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Limite do rate limit do gateway (`gateway.rate-limit` no Config Server). */
@ConfigurationProperties(prefix = "gateway.rate-limit")
public class GatewayRateLimitProperties {

    private int perSecond = 5;

    public int getPerSecond() {
        return perSecond;
    }

    public void setPerSecond(int perSecond) {
        this.perSecond = perSecond;
    }
}
