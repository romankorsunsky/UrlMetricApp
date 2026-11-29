package dev.kors.roma.urlservice.settings;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix="app.redis")
@Component
@Getter
@Setter
public class RedisSettings {
    private String host;
    private int port;
}
