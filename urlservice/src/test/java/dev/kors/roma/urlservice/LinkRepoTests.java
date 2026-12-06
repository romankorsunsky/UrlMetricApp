package dev.kors.roma.urlservice;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.rabbitmq.client.Connection;

import dev.kors.roma.urlservice.models.User;
import dev.kors.roma.urlservice.repositories.LinkRepository;
import dev.kors.roma.urlservice.repositories.UserRepository;
import dev.kors.roma.urlservice.services.UrlProcessorService;

@SpringBootTest(properties = {"grpc.server.port=0",
    "app.redis.host=localhost",
    "app.redis.port=7667",
    "app.rabbitmq.host=localhost",
    "app.rabbitmq.port=5672",
    "app.rabbitmq.vhost=/",
    "app.rabbitmq.username=guest",
    "app.rabbitmq.password=guest"})
public class LinkRepoTests {

    @TestConfiguration
    static class FakeRabbitConfig {

        @Bean
        @Primary
        @Qualifier("mainConnection")
        Connection fakeRabbitConnection() {
            return mock(Connection.class, RETURNS_DEEP_STUBS);
        }
    }

    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-trixie");

    @Autowired
    private LinkRepository linkRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private UrlProcessorService urlService;
    
    @Test
    void testLongUrlProjectionWorks() throws Exception{
        var longUrl = "https://www.google.com";
        var uuid = UUID.randomUUID();
        userRepo.save(new User(uuid));
        var linkRes = urlService.createLink(longUrl, uuid);
        // can throw, but it's in a test so it's ok
        var link = linkRepo.findById(linkRes.get().getId()).get();
        var retUrl = link.getLongUrl();
        var longDto = linkRepo.findLongUrlByShortUrl(link.getShortUrl());
        assertTrue(retUrl.equalsIgnoreCase(longDto.get().longUrl()));
    }

    @BeforeAll 
    static void start(){
        postgres.addExposedPort(7654);
		postgres.withInitScript("schema.sql");
		postgres.start();
    }
}
