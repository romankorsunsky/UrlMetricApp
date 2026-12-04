package dev.roma.kors.qrservice.services;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import dev.roma.kors.Qrimg.QrImageRequest;
import dev.roma.kors.Qrimg.QrImageResponse;
import dev.roma.kors.qrservice.utils.QrGenUtil;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

public class QrServiceTests {

    @Test
    @SuppressWarnings("unchecked")
    public void sendImagesOnNextCallsOnErrorWhenCreateQRImageThrows() throws Exception {
        QrGenUtil qrGenUtil = mock(QrGenUtil.class);
        when(qrGenUtil.createQRImage(anyString(), anyBoolean()))
            .thenThrow(new IllegalArgumentException("Bad URL"));

        StreamObserver<QrImageResponse> responseObserver = mock(StreamObserver.class);
        QrService service = new QrService(qrGenUtil);

        StreamObserver<QrImageRequest> requestObserver = service.sendImages(responseObserver);
        requestObserver.onNext(QrImageRequest.newBuilder().setUrl("https://example.com").build());

        ArgumentCaptor<Throwable> errorCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(responseObserver).onError(errorCaptor.capture());
        assertEquals(Status.Code.INVALID_ARGUMENT, Status.fromThrowable(errorCaptor.getValue()).getCode());
        verify(responseObserver, never()).onNext(any());
        verify(qrGenUtil).createQRImage("https://example.com", false);
    }

    @Test 
    @SuppressWarnings("unchecked")
    public void sendImagesCompletesSendingImageResponseQr() throws Exception {
        byte[] res = {1,2,3};
        QrGenUtil qrGenUtil = mock(QrGenUtil.class);

        when(qrGenUtil.createQRImage("http://www.example.com",false)).
            thenReturn(res);

        StreamObserver<QrImageResponse> responseObserver = mock(StreamObserver.class);
        QrService qrService = new QrService(qrGenUtil);

        StreamObserver<QrImageRequest> requestObserver = qrService.sendImages(responseObserver);
        ArgumentCaptor<QrImageResponse> argCapt = ArgumentCaptor.forClass(QrImageResponse.class);
        QrImageRequest request = QrImageRequest.newBuilder().
            setUrl("http://www.example.com").
            build();
        requestObserver.onNext(request);
        verify(responseObserver).onNext(argCapt.capture());
        byte[] actual = argCapt.getValue().getImageBytes().toByteArray();

        assertArrayEquals(res,actual);
        requestObserver.onCompleted();
        verify(responseObserver).onCompleted();
    }
}
