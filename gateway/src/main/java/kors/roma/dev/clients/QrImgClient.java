package kors.roma.dev.clients;

import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import kors.roma.dev.QrImageServiceGrpc;
import kors.roma.dev.Qrimg;
import kors.roma.dev.Qrimg.QrImageRequest;

@Service
public class QrImgClient {
    
    private final QrImageServiceGrpc.QrImageServiceStub client;

    @Autowired
    public QrImgClient(@Qualifier("roundRobinManagedChannel") ManagedChannel chan){
        this.client = QrImageServiceGrpc.newStub(chan);
    }

    public Map<String,byte[]> getImagesMap(List<String> urls) throws InterruptedException{

        final AtomicBoolean streamActive = new AtomicBoolean(true);
        final CountDownLatch finLatch = new CountDownLatch(1);
        final Map<String,byte[]> result = new Hashtable<>();

        StreamObserver<Qrimg.QrImageResponse> responseObserver = new StreamObserver<Qrimg.QrImageResponse>() {
            
            @Override
            public void onNext(Qrimg.QrImageResponse resp) {
                String original = resp.getOriginalUrl();
                byte[] imageBytes = resp.getImageBytes().toByteArray();
                result.put(original,imageBytes);
            }

            /**
             * Actually here I would somewhat take care.
             * As this is just an excercise, I just log and finish, but,
             * I would probably make sense to just discard bad responses and
             * return to the user the properly formed Pre-Signed URLs.
             */
            @Override
            public void onError(Throwable t) {
                Status status = Status.fromThrowable(t);
                System.out.println(status.toString());
                streamActive.set(false);
                finLatch.countDown();
            }

            @Override
            public void onCompleted() {
                streamActive.set(false);
                finLatch.countDown();
            }
            
        };

        var reqObserver = client.sendImages(responseObserver);

        
        for(String url: urls){
            if(!streamActive.get()){
                // stream is closed, return result
                // for the ones we sent before stream closed
                return result;
            }
            // simulating delay just to test something I was curious about
            reqObserver.onNext(QrImageRequest.newBuilder()
                .setUrl(url)
                .build());
            if(finLatch.getCount() == 0){
                return result;
            }
        }
        reqObserver.onCompleted();

        finLatch.await(urls.size(), TimeUnit.SECONDS); // give 1 seconds for each round trip
        return result;
    }
}
