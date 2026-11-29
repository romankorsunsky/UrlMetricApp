package kors.roma.dev.clients;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import kors.roma.dev.AuthRequest;
import kors.roma.dev.AuthResponse;
import kors.roma.dev.AuthServiceGrpc;
import kors.roma.dev.dto.request.AuthRequestDTO;
import kors.roma.dev.grpc_cfg.GrpcServerConfig;

@Component
public class AuthClient{
    private final AuthServiceGrpc.AuthServiceBlockingStub blockingStub;
    
    @Autowired
    public AuthClient(GrpcServerConfig cfg){
        ManagedChannel chan = ManagedChannelBuilder
            .forAddress(cfg.getHost(), Integer.parseInt(cfg.getPort()))
            .usePlaintext()
            .build();

            blockingStub = AuthServiceGrpc.newBlockingStub(chan);
    }

    public AuthResponse authenticateUser(AuthRequestDTO req) throws RuntimeException{
        var request = AuthRequest.newBuilder()
            .setUsername(req.username())
            .setPassword(req.password())
            .build();

        AuthResponse resp;
        try{
            resp = blockingStub.authenticateUser(request);
            return resp;
        }
        catch(RuntimeException ex){
            //log or something
            throw new RuntimeException("something went wrong with the gRPC auth service!");
        }
    }
}