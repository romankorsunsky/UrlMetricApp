package dev.kors.roma.urlservice;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.postgresql.PostgreSQLContainer;

import dev.kors.roma.urlservice.models.User;
import dev.kors.roma.urlservice.repositories.LinkRepository;
import dev.kors.roma.urlservice.repositories.UserRepository;
import dev.kors.roma.urlservice.services.UrlService;

@SpringBootTest
public class LinkRepoTests {

    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-trixie");

    @Autowired
    private LinkRepository linkRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private UrlService urlService;
    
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
