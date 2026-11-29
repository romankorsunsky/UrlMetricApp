package dev.kors.roma.urlservice.services;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;


import com.fasterxml.uuid.Generators;

import dev.kors.roma.urlservice.Linkservice.MatchingLongUrlRequest;
import dev.kors.roma.urlservice.Linkservice.MatchingLongUrlResponse;
import dev.kors.roma.urlservice.Linkservice.ShortUrlCreateRequest;
import dev.kors.roma.urlservice.Linkservice.ShortUrlResponse;
import dev.kors.roma.urlservice.UrlServiceGrpc.UrlServiceImplBase;
import dev.kors.roma.urlservice.dtos.requests.LongUrl;
import dev.kors.roma.urlservice.models.Link;
import dev.kors.roma.urlservice.models.User;
import dev.kors.roma.urlservice.repositories.LinkRepository;
import dev.kors.roma.urlservice.repositories.UserRepository;
import dev.kors.roma.urlservice.utils.Base62Codec;
import dev.kors.roma.urlservice.utils.UrlVerifier;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;


@GrpcService 
public class UrlProcessorService extends UrlServiceImplBase{

    private final ConcurrentHashMap<String, Future<String>> inFlightDBHitMap;
    private final ExecutorService executor;
    private final LinkRepository linkRepository;
    private final CachingService cache;
    private final UserRepository userRepository;
    private final long TTL_MS;
    
    public UrlProcessorService(UserRepository userRepository,
        LinkRepository linkRepository,CachingService cacheServ){
        this.inFlightDBHitMap = new ConcurrentHashMap<>();
        this.executor = Executors.newSingleThreadExecutor();
        this.userRepository = userRepository;
        this.linkRepository = linkRepository;
        this.cache = cacheServ;
        this.TTL_MS = 10 * 60 * 1000; //10 minutes
    }


    @Override 
    public void createShortUrl(ShortUrlCreateRequest request, StreamObserver<ShortUrlResponse> respObserver){
        String longUrl = request.getUrl();
        if (longUrl == null) {
            respObserver.onError(
                Status.INVALID_ARGUMENT.
                withDescription("URL cannot be empty").
                asRuntimeException()
            );
        }
        try{
            UUID uid = UUID.fromString(request.getUserId());
            if (uid == null) {
                respObserver.onError(
                    Status.INVALID_ARGUMENT.
                    withDescription("User ID cannot be null").
                    asRuntimeException()
                );
            }
            Optional<Link> res = createLink(longUrl, uid);
            if(res.isEmpty()) {
                respObserver.onError(
                    Status.INTERNAL.
                    withDescription("Internal error.").
                    asRuntimeException()
                );
            }
            Link link = res.get();
            String shortUrl = link.getShortUrl();

            ShortUrlResponse resp = ShortUrlResponse.newBuilder().
                setUrl(shortUrl).build();

            respObserver.onNext(resp);
            respObserver.onCompleted();

        }
        catch(IllegalArgumentException e){
            respObserver.onError(
                Status.INVALID_ARGUMENT.
                withDescription("malformed UUID").
                asRuntimeException()
            );
        }
        
    }

    @Override 
    public void getLongUrl(MatchingLongUrlRequest request, StreamObserver<MatchingLongUrlResponse> respObserver){
        //here I need to think about thundering herd as well. but ive taken care of in the getLongUrl
        var res = getLongUrl(request.getUrl());
        if (res.isEmpty()){
            respObserver.onError(
                Status.INVALID_ARGUMENT.
                withDescription("Invalid short URL").
                asRuntimeException());
        }
        String longUrl = res.get();
        if (longUrl == null) {
            respObserver.onError(
                Status.INVALID_ARGUMENT.
                withDescription("Internal error").
                asRuntimeException());
        }

        MatchingLongUrlResponse resp = MatchingLongUrlResponse.newBuilder().
            setUrl(longUrl).build();
        respObserver.onNext(resp);
        respObserver.onCompleted();
    }



    /**
     * creates a Link
     * @param url - the long, original url to which we redirect
     * @param uid - the UUID of the User registering an entry for mapping
     * @return Returns an Optinal with Link if successfully created
     */
    public Optional<Link> createLink(String url,UUID uid) throws IllegalArgumentException
    {
        if(!UrlVerifier.isValidUrl(url)){
            return Optional.empty();
        }
    
        Optional<User> userResult = userRepository.findById(uid);
        if(!userResult.isPresent()){
            return Optional.empty();
        }
        User user = userResult.get();
        UUID newId = Generators.timeBasedEpochGenerator().generate();
        String shortUrl = Base62Codec.encode(newId);
        Link link = new Link(newId,shortUrl, url, user);
        link = linkRepository.save(link);
        return Optional.ofNullable(link);
    }

    /**
     * Returns an Optional with the Long URL inside, an empty Optional if url null or error
     * @param shortUrl
     * @return Optional<String> - The long URL matching the provided short URL
     */
    private Optional<String> getLongUrl(String shortUrl) {
        try {
            //try cache
            String cached = cache.get(shortUrl);
            if(cached != null){
                return Optional.of(cached);
            }
            // we make a DB hit
            Future<String> res = executor.submit(() -> {
                Optional<LongUrl> urlOpt = linkRepository.findLongUrlByShortUrl(shortUrl);
                if (urlOpt.isEmpty()) {
                    return null;
                }
                return urlOpt.get().longUrl();
            });
            
            inFlightDBHitMap.put(shortUrl,res);

            String longUrl = inFlightDBHitMap.get(shortUrl).get();
            if (longUrl == null){
                return Optional.empty();
            }
            //put in cache and return
            cache.put(shortUrl, longUrl, TTL_MS);
            return Optional.of(longUrl);
        } 
        catch (Exception e) {
            return Optional.empty();
        }
    }
    
    
}
