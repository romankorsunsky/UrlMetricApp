package dev.kors.roma.urlservice.settings;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties(prefix="app.rabbitmq")
@Getter
@Setter
public class RabbitSettings {
    private String host;
    private Integer port;
    private String username;
    private String password;
    private String vhost;
}
