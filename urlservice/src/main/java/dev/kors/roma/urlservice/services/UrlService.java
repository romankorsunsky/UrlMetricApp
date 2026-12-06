package dev.kors.roma.urlservice.services;

import java.util.Optional;
import java.util.UUID;

import dev.kors.roma.urlservice.models.Link;


public interface UrlService {

    /**
     * Processes the shortening of a URL.
     * @param url - URL string representation to be processed.
     * @return Optinal with Link that holds metadata + URL.
     */
    public Optional<Link> createLink(String url,UUID uid);

    /**
     * Get the original URL the agent is supposed to visit.
     * @param shortUrl
     * @return Optional with the original URL we redirect to later.
     */
    public Optional<String> getLongUrl(String shortUrlId);
}
