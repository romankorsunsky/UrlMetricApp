package dev.kors.roma.urlservice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.uuid.Generators;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.redis.testcontainers.RedisContainer;

import dev.kors.roma.urlservice.messaging.MessageProcessor;
import dev.kors.roma.urlservice.messaging.UserEvent;

import dev.kors.roma.urlservice.repositories.UserRepository;
import dev.kors.roma.urlservice.services.CachingService;

@SpringBootTest
public class UserEventCbIT {
    private static Logger logger = LoggerFactory.getLogger(UserEventCbIT.class);

    static RedisContainer redis = new RedisContainer("redis:8-trixie");

	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-trixie");

	static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4");
    
    static final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    CachingService cache;

    @Autowired 
    UserRepository userRepo;

    MessageProcessor msgProc;

    @Autowired
    ConnectionFactory connFac;

    @Test 
    void redisCacheWorksTest(){
        try {
            cache.put("someShortUrl", "theLongUrl", 5);
            var res = cache.get("someShortUrl");
            assertEquals("theLongUrl", res);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test 
    void rabbitUserPublishWorks() throws IOException, TimeoutException, InterruptedException{
        Connection conn = connFac.newConnection();
        var chan = conn.openChannel().get();

        String id = Generators.defaultTimeBasedGenerator().generate().toString();
        UserEvent evt = new UserEvent(
            id,
            "Romanz",
            "Roman",
            "Korsunsy",
            "some@email.com",
            "USER_CREATED");
        String body = mapper.writeValueAsString(evt);
        
        Thread.sleep(Duration.of(5, ChronoUnit.SECONDS)); //let everything stabilize

        logger.debug("Publising UsrEvent with UUID: {}",id);
        chan.basicPublish(
            "users-exchange",
            "", 
            null, 
            body.getBytes(StandardCharsets.UTF_8));

        Thread.sleep(Duration.of(2, ChronoUnit.SECONDS)); //let message propagate
        var it = userRepo.findAll().iterator();
        List<String> ids = new ArrayList<>();
        while (it.hasNext()){
            var usr = it.next();
            ids.add(usr.getId().toString());
        }
        assertEquals(false, ids.isEmpty());
        logger.debug("got user with UUID: {}", ids.getFirst());
    }


	@BeforeAll
	static void startContainers(){
		redis.addExposedPort(7667);
		redis.start();
		
		postgres.addExposedPort(7654);
		postgres.withInitScript("schema.sql");
		postgres.start();

        // rabbit = rabbit.withEnv(Map.of(
        //     "RABBITMQ_DEFAULT_USER","user",
        //     "RABBITMQ_DEFAULT_PASS","userpassword",
        //     "RABBITMQ_DEFAULT_VHOST","rmq_vhost"
        // ));
		rabbit.start();
	}

    @DynamicPropertySource
    static void rabbitProperties(DynamicPropertyRegistry reg){
        reg.add("app.rabbitmq.host", () -> rabbit.getHost());
        reg.add("app.rabbitmq.port", () -> rabbit.getAmqpPort());
        reg.add("app.rabbitmq.vhost", () -> "/");
        reg.add("app.rabbitmq.username", () -> "guest");
        reg.add("app.rabbitmq.password", () -> "guest");

    }

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry reg) {
        reg.add("app.redis.host", () -> redis.getHost());
        reg.add("app.redis.port", () -> String.valueOf(redis.getRedisPort()));
    }

	// @AfterAll
	// static void stopContainers(){
	// 	redis.stop();
	// 	postgres.stop();
	// 	rabbit.stop();
	// }
}
