package kors.roma.dev.grpc_cfg;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Configuration
@Data
@ConfigurationProperties(prefix="grpc.server")
public class GrpcServerConfig {
    private String host;
    private String port;
}
