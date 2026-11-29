package dev.kors.roma.urlservice.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dev.kors.roma.urlservice.dtos.requests.LongUrl;
import dev.kors.roma.urlservice.models.Link;

@Repository
public interface LinkRepository extends CrudRepository<Link, UUID>{

    @Query("SELECT new dev.kors.roma.urlservice.dtos.requests.LongUrl(l.longUrl) FROM Link l WHERE l.shortUrl =:shortUrl")
    public Optional<LongUrl> findLongUrlByShortUrl(@Param("shortUrl") String shortUrl);
}
