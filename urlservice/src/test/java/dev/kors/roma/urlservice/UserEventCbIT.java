package dev.kors.roma.urlservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.uuid.Generators;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.redis.testcontainers.RedisContainer;

import dev.kors.roma.urlservice.Linkservice.ShortUrlCreateRequest;
import dev.kors.roma.urlservice.Linkservice.ShortUrlResponse;
import dev.kors.roma.urlservice.messaging.MessageProcessor;
import dev.kors.roma.urlservice.messaging.UserEvent;
import dev.kors.roma.urlservice.models.Link;
import dev.kors.roma.urlservice.models.User;
import dev.kors.roma.urlservice.repositories.LinkRepository;
import dev.kors.roma.urlservice.repositories.UserRepository;
import dev.kors.roma.urlservice.services.CachingService;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.common.util.SocketUtils;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserEventCbIT {
    @Value("${grpc.server.port}")
    private int GRPC_PORT;
    private static Logger logger = LoggerFactory.getLogger(UserEventCbIT.class);

    static RedisContainer redis = new RedisContainer("redis:8-trixie");

    //  btw , this @ServiceConnection annotation is what tells Spring runtime to 
    //  look f
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-trixie");
	static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4");
    static final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    CachingService cache;

    @Autowired
    UserRepository userRepo;

    @Autowired 
    LinkRepository linkRepo;

    @Autowired
    ConnectionFactory connFac;

    MessageProcessor msgProc;

    @Test
    @Order(3)
    void longUrlTranslationWorks(){
        //  add user
        UUID id = Generators.timeBasedEpochGenerator().generate();
        User usr = new User(id);
        userRepo.save(usr);
        
        //  create a long-short url pair
        String longUrl = "https://tenor.com/en-GB/view/boxing-cat-funny-cat-cat-boxing-gif-4819533712654803508";
        ManagedChannel ch = ManagedChannelBuilder.
            forAddress("localhost", GRPC_PORT).
            build();

        UrlServiceGrpc.UrlServiceBlockingStub bStub = UrlServiceGrpc.newBlockingStub(ch);

        ShortUrlCreateRequest req = ShortUrlCreateRequest.newBuilder()
            .setUrl(longUrl).
            setUserId(id.toString())
            .build();

        try{
            ShortUrlResponse resp = bStub.createShortUrl(req);
            String shortUrlId = resp.getUrlId();
            Optional<Link> link = linkRepo.findById(UUID.fromString(shortUrlId));
            if(link.isEmpty()){
                fail("FAILED BECAUSE DIDN'T FIND MATHCING LINK IN DB");
            }
            String longUrlFromDb = link.get().getLongUrl();
            assertEquals(longUrl, longUrlFromDb);
        }
        catch(StatusRuntimeException e){
            logger.debug(Status.fromThrowable(e).getDescription());
        }


    }

    @Test
    @Order(1)
    void redisCacheWorksTest(){
        try {
            cache.put("someShortUrl", "theLongUrl", 5);
            var res = cache.get("someShortUrl");
            assertEquals("theLongUrl", res);
        } catch (Exception e) {
            logger.debug(Arrays.stream(e.getStackTrace()).
                map(stObj -> stObj.toString()).
                collect(new Collector<String,StringBuilder,String>() {

                    @Override
                    public Supplier<StringBuilder> supplier() {
                        return () -> new StringBuilder();
                    }

                    @Override
                    public BiConsumer<StringBuilder, String> accumulator() {
                        return (sb, s) -> {
                            sb.append(s + "/n");
                        };
                    }

                    @Override
                    public BinaryOperator<StringBuilder> combiner() {
                        return (sbl,sbr) -> {
                            return sbl.append(sbr.toString());
                        };
                    }

                    @Override
                    public Function<StringBuilder, String> finisher() {
                        return (sb) -> {return sb.toString();};
                    }

                    @Override
                    public Set<Characteristics> characteristics() {
                        return Set.of(Characteristics.UNORDERED);
                    }
                    
                }));
        }
    }

    @Test
    @Order(2)
    void rabbitUserPublishWorks() throws IOException, TimeoutException, InterruptedException{
        Connection conn = connFac.newConnection();
        Channel chan = conn.openChannel().get();

        String id = Generators.defaultTimeBasedGenerator().generate().toString();
        UserEvent evt = new UserEvent(
            id,
            "Romanz",
            "Roman",
            "Korsunsy",
            "some@email.com",
            "USER_CREATED");
        String body = mapper.writeValueAsString(evt);
        
        //    let everything stabilize
        Thread.sleep(Duration.of(1, ChronoUnit.SECONDS)); 

        logger.debug("Publishing UsrEvent with UUID: {}",id);
        chan.basicPublish(
            "users-exchange",
            "", 
            null, 
            body.getBytes(StandardCharsets.UTF_8));
        
        //    let message propagate
        Thread.sleep(Duration.of(1, ChronoUnit.SECONDS));
        var it = userRepo.findAll().iterator();
        List<String> ids = new ArrayList<>();
        while (it.hasNext()){
            var usr = it.next();
            ids.add(usr.getId().toString());
        }
        assertEquals(false, ids.isEmpty());
        logger.debug("got user with UUID: {}", ids.getFirst());
    }
    @DynamicPropertySource
    static void grpcProperties(DynamicPropertyRegistry reg){
        reg.add("grpc.server.port", () -> SocketUtils.findAvailableTcpPort(8000));
    }


	@BeforeAll
	static void startContainers(){
		redis.addExposedPort(7667);
		redis.start();
		
		postgres.addExposedPort(7654);
		postgres.withInitScript("schema.sql");
		postgres.start();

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

	@AfterAll
	static void stopContainers(){
        redis.stop();
        postgres.stop();
        rabbit.stop();
    }
}
