package dev.kors.roma.urlservice.dtos.mappers;

import dev.kors.roma.urlservice.dtos.responses.UrlShortenResponse;

public class LinkToUrlShortenResponseMapper {
    /**
     * Static method to map short code + doman to a proper link
     * Example: prefix like <DOMAIN_NAME>/api/short and a short code
     * like a1b2c3, the final url will be <DOMAIN_NAME>/api/short/a1b2c3
     * @param shortCode 
     * @param prefix
     * @return UrlShortenResponse - a dto for a response with the shortened url
     */
    public static UrlShortenResponse map(String shortCode,String prefix){
        return new UrlShortenResponse(prefix + shortCode);
    }
}
