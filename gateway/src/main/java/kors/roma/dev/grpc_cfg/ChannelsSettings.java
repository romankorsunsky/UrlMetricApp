package kors.roma.dev.grpc_cfg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

@Configuration
public class ChannelsSettings {

    @Value("${application.grpc.channel.jsonconfig.path}")
    private String cfgPathStr;

    @Bean("customServiceConfigMap")
    public Map<String,?> customServiceCfg(){
        var path = Path.of(cfgPathStr);
        var currDir = System.getProperty("user.dir");
        try{
            String lines = Files.readString(path);
            Gson gson = new Gson();
            var type = new TypeToken<Map<String,Object>>() {}.getType();
            Map<String,Object> map = gson.fromJson(lines, type);
            return map;
        }
        catch (IOException e){
            //log it and shut down
            throw new RuntimeException(currDir);
        }
        
    }

    // Round Robin strategy for client side load balancing 
    @Bean("roundRobinManagedChannel")
    public ManagedChannel managedChannelRR(@Qualifier("customServiceConfigMap") Map<String,?> cfgMap){
        var chan = ManagedChannelBuilder//.forTarget("localhost")
            .forAddress("localhost", 9090)
            //.defaultServiceConfig(cfgMap)
            .defaultLoadBalancingPolicy("round_robin")
            .enableRetry()
            .usePlaintext() // <--- REMOVE IT !
            .build();
        
        return chan;
    }
}