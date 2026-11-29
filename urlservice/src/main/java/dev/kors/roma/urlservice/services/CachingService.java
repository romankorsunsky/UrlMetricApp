package dev.kors.roma.urlservice.services;

public interface CachingService {
    /**
     * 
     * @param shortUrl - the short url is the key
     * @param longUrl - the original, long url
     * @param ttl - TTL in milliseconds
     * @throws RuntimeException
     */
    public void put(String key,String longUrl,long ttl) throws RuntimeException;

    /**
     * 
     * @param shortUrl - the key
     * @return the long (original) URL, or null if absent
     * @throws Exception
     */
    public String get(String shortUrl) throws Exception;
}
