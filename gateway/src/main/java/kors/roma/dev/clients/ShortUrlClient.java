package kors.roma.dev.clients;

import dev.kors.roma.urlservice.UrlServiceGrpc;
import dev.kors.roma.urlservice.Linkservice.MatchingLongUrlRequest;
import dev.kors.roma.urlservice.Linkservice.MatchingLongUrlResponse;
import dev.kors.roma.urlservice.Linkservice.ShortUrlCreateRequest;
import dev.kors.roma.urlservice.Linkservice.ShortUrlResponse;
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import kors.roma.dev.grpc_cfg.GrpcServerConfig;

import java.security.InvalidParameterException;

public class ShortUrlClient {
    private final UrlServiceGrpc.UrlServiceBlockingStub blockingClient;

    public ShortUrlClient(GrpcServerConfig cfg){
        ManagedChannel ch = ManagedChannelBuilder.
            forAddress(cfg.getHost(), Integer.valueOf(cfg.getPort())).
            usePlaintext().
            build();
        blockingClient = UrlServiceGrpc.newBlockingStub(ch);
    }

    public String shortenUrl(String longUrl) throws StatusException{
        ShortUrlResponse resp = blockingClient.createShortUrl(
        ShortUrlCreateRequest.newBuilder().
            setUrl(longUrl).
            setUserId(longUrl).
            build());
        
        String shortUrl = resp.getUrl();
        if(shortUrl.isBlank()){
            throw new StatusException(Status.INTERNAL);
        }
        return shortUrl;
    }

    public String getOriginalUrl(String shortUrl) throws StatusException{
        if(shortUrl == null){
            throw new InvalidParameterException("shortUrl is null.");
        }

        MatchingLongUrlResponse resp = blockingClient.getLongUrl(
            MatchingLongUrlRequest.newBuilder().
                setUrl(shortUrl).
                build()
        );

        if(!resp.hasUrl() || resp.getUrl().isBlank()){
            throw new StatusException(Status.INTERNAL);
        }

        return resp.getUrl();
    }
}
