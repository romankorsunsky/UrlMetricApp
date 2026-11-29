package dev.roma.kors.qrservice.services;

import com.google.protobuf.ByteString;

import dev.roma.kors.QrImageServiceGrpc;
import dev.roma.kors.Qrimg.QrImageRequest;
import dev.roma.kors.Qrimg.QrImageResponse;
import dev.roma.kors.qrservice.utils.QrGenUtil;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class QrService extends QrImageServiceGrpc.QrImageServiceImplBase{
    
    private final QrGenUtil qrGenUtil;

    public QrService(QrGenUtil util){
        this.qrGenUtil = util;
    }
    
    @Override
    public StreamObserver<QrImageRequest> sendImages(StreamObserver<QrImageResponse> responseObserver){
        return new StreamObserver<QrImageRequest>(){

            @Override
            public void onNext(QrImageRequest value) {
                
                try{
                    if(!value.hasUrl()){
                        System.out.println("ERROR IN URL;");
                        responseObserver.onError(
                            Status.INVALID_ARGUMENT.asException()
                        );
                    }
                    String originalUrl = value.getUrl();
                    byte[] imageBytes = qrGenUtil.createQRImage(originalUrl, false);
                    QrImageResponse resp = QrImageResponse.newBuilder()
                        .setOriginalUrl(originalUrl)
                        .setImageBytes(ByteString.copyFrom(imageBytes))
                        .build();
                    responseObserver.onNext(resp);
                }
                catch (Exception e){
                    System.out.println("BAD ARGUMENT");
                    responseObserver.onError(
                        Status.INVALID_ARGUMENT.asException()
                    );
                }
        }
            @Override
            public void onError(Throwable t) {
                // log the error received from the client
                Status st = Status.fromThrowable(t);
                System.out.println(st.toString());
            }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }
            
        };
    }
}
