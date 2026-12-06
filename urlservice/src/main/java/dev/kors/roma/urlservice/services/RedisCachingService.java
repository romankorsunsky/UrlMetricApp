package dev.kors.roma.urlservice.services;

import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import io.lettuce.core.RedisClient;
import io.lettuce.core.SetArgs;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;
import io.lettuce.core.support.ConnectionPoolSupport;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class RedisCachingService implements CachingService{

    private final GenericObjectPool<StatefulRedisConnection<String,String>> pool;
    private final int MAX_CONNS = 1;
    
    public RedisCachingService(RedisClient redisClient){
        this.pool = ConnectionPoolSupport.createGenericObjectPool(
            () -> redisClient.connect(), 
            new GenericObjectPoolConfig<>()
        );
        pool.setMaxTotal(MAX_CONNS);
    }

    /**
     *  @param shortUrlId - the shortened url, serves as a key
     *  @param longUrl - the value we want to cache actually
        @param ttl - TTL in seconds
     */
    @Override
    public void put(String shortUrlId,String longUrl,long ttl) 
        throws RuntimeException
    {
        StatefulRedisConnection<String,String> conn = null;
        try{
            conn = pool.borrowObject();
            RedisCommands<String,String> commands = conn.sync();
            SetArgs args = new SetArgs();
            args.ex(ttl);
            commands.set(shortUrlId, longUrl, args);
        }        
        catch (Exception e){
            throw new RuntimeException();
        }
        finally{
            if(conn != null)
                pool.returnObject(conn);
        }
    }

    @Override
    public String get(String key) throws Exception{
        StatefulRedisConnection<String,String> conn = null;
        try{
            conn = pool.borrowObject();
            RedisCommands<String,String> commands = conn.sync();
            String res = commands.get(key);
            return res;
        }
        finally{
            if(conn != null)
                pool.returnObject(conn);
        }
    }
    
}
