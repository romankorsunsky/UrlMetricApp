package dev.kors.roma.urlservice.messaging;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import javax.annotation.concurrent.GuardedBy;
import javax.annotation.concurrent.ThreadSafe;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

import dev.kors.roma.urlservice.repositories.UserRepository;

@Component
@ThreadSafe 
public class MessageProcessor implements SmartLifecycle{
    

    // could just synchronize on 'this'
    @GuardedBy("lock")
    private volatile boolean running;

    private final Channel rmqChannel;
    private final String Q_NAME = "url-service-user-events";
    private final String USERS_XCHNG = "users-exchange";
    private final UserRepository userRepo;
    private final int PREFETCH_COUNT = 1;

    private final Lock lock = new ReentrantLock(true);

    public MessageProcessor(Connection conn,
        UserRepository userRepository) throws IOException
    {   
        this.rmqChannel = conn.createChannel();
        this.userRepo = userRepository;
        this.running = false; // constructor defaults to 'false', but make it deliberate
    }

    private void init(Channel chan) throws IOException{

        Map<String,Object> args = Map.of("x-queue-type", "quorum");
        boolean autoAck = false;
        boolean durable = true;
        boolean exclusive = false; //true makes no sense on durable
        boolean autoDel = false;
        
        chan.exchangeDeclare(USERS_XCHNG, BuiltinExchangeType.FANOUT, durable);
        chan.queueDeclare(Q_NAME, durable, exclusive, autoDel, args);
        //fanout exchage, so key will get ignored anyway
        chan.queueBind(Q_NAME, USERS_XCHNG, "");
        chan.basicQos(PREFETCH_COUNT);
        chan.basicConsume(Q_NAME,autoAck,new UserEventCallback(chan, userRepo));
    }

    @Override
    public void start() {
        lock.lock();
        try {
            init(this.rmqChannel);
            running = true;
        } catch (IOException e) {
            //log and quit now just printtrace
            e.printStackTrace();
            running = false;
        }
        finally {
            lock.unlock();
        }
    }

    @Override
    public void stop() {
        lock.lock();
        try{
            rmqChannel.close();
        }
        catch (Exception e){
            //
        }
        finally{
            running = false;
            lock.unlock();
        }
    }

    @Override
    public boolean isRunning() {
        lock.lock();
        try{
            Channel chan = rmqChannel;
            return running && chan.isOpen();
        }
        finally{
            lock.unlock();
        }
    }
}
