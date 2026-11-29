package dev.kors.roma.urlservice.messaging;

import java.io.IOException;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;

import dev.kors.roma.urlservice.models.User;
import dev.kors.roma.urlservice.repositories.UserRepository;


public class UserEventCallback extends DefaultConsumer{
    
    private final ObjectMapper objMapper = new ObjectMapper();

    private final UserRepository userRepo;

    public UserEventCallback(Channel channel, UserRepository userRepo) {
        super(channel);
        this.userRepo = userRepo;
    }
    
    @Override
    public void handleDelivery(String consumerTag,Envelope envelope,
        AMQP.BasicProperties props, byte[] body) throws IOException
    {   
        try {
            var msg = objMapper.readValue(body,UserEvent.class);
            UUID uid = UUID.fromString(msg.id());
            User usr = new User(uid);
            userRepo.save(usr);
            getChannel().basicAck(envelope.getDeliveryTag(), false);
        } catch (IOException e) {
            //log malformed UUID before NACK
            getChannel().basicNack(envelope.getDeliveryTag(), false, false);
        }
    }
}
