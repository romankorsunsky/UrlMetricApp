package kors.roma.dev.clients;

import org.springframework.stereotype.Service;

import io.grpc.ManagedChannelBuilder;
import kors.roma.dev.RegServiceGrpc;
import kors.roma.dev.RegistrationReq;
import kors.roma.dev.RegistrationResponse;
import kors.roma.dev.dto.request.RegistrationRequestDTO;
import kors.roma.dev.grpc_cfg.GrpcServerConfig;

@Service
public class RegistrationClient {
    private final RegServiceGrpc.RegServiceBlockingStub blockingClient;

    public RegistrationClient(GrpcServerConfig cfg){
        var chan = ManagedChannelBuilder
            .forAddress(cfg.getHost(), Integer.parseInt(cfg.getPort()))
            .usePlaintext()
            .build();
        blockingClient = RegServiceGrpc.newBlockingStub(chan);
    }

    public RegistrationResponse tryCallRegisterUser(RegistrationRequestDTO regReq) throws Exception{
        var req = RegistrationReq.newBuilder().setUsername(regReq.Username())
            .setPassword(regReq.Password())
            .setEmail(regReq.Email())
            .build();
            
        try{
            RegistrationResponse resp = blockingClient.registerUser(req);
            return resp;
        }
        catch (Exception e){
            throw new RuntimeException("gRPC error: " + e.getMessage(), e);  // pass e as the cause!
        }
    }
}
