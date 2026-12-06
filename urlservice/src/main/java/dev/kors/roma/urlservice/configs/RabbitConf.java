package dev.kors.roma.urlservice.configs;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import dev.kors.roma.urlservice.settings.RabbitSettings;

@Configuration
public class RabbitConf {
    
    private final RabbitSettings rabbitSettings;

    public RabbitConf(RabbitSettings rabbitSettings){
        this.rabbitSettings = rabbitSettings;
    }

    @Bean
    public ConnectionFactory connectionFactory(){
        var connFac = new ConnectionFactory();
        connFac.setHost(rabbitSettings.getHost());
        connFac.setPort(rabbitSettings.getPort());
        connFac.setVirtualHost(rabbitSettings.getVhost());
        connFac.setUsername(rabbitSettings.getUsername());
        connFac.setPassword(rabbitSettings.getPassword());
        return connFac;
    }


    // This one is the main connection, 1 per ap as per RabbitMQ team's advice
    // That's why we have a connection factory bean separate just in case for more
    // connections
    @Bean
    @Lazy 
    @Qualifier("mainConnection")
    public Connection rabbitConnection(@Autowired ConnectionFactory connfac)
        throws IOException, TimeoutException
    {
        return connfac.newConnection();
    }
    
}
