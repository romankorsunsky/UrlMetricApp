package dev.kors.roma.urlservice.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.kors.roma.urlservice.settings.RedisSettings;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;

@Configuration
public class RedisConfig {
    private final RedisSettings settings;

    @Autowired
    public RedisConfig(RedisSettings settings){
        this.settings = settings;
    }

    @Bean
    public RedisClient redisClient(){
        RedisURI uri = RedisURI.create(
            settings.getHost(),
            settings.getPort());
        return RedisClient.create(uri);
    }
}
