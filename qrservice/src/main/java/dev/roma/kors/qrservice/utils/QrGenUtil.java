package dev.roma.kors.qrservice.utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

// import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
// import software.amazon.awssdk.core.sync.RequestBody;
// import software.amazon.awssdk.regions.Region;
// import software.amazon.awssdk.services.s3.S3Client;
// import software.amazon.awssdk.services.s3.model.GetObjectRequest;
// import software.amazon.awssdk.services.s3.model.PutObjectRequest;
// import software.amazon.awssdk.services.s3.model.S3Exception;
// import software.amazon.awssdk.services.s3.presigner.S3Presigner;
// import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
// import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@Component
public class QrGenUtil {

    private final BarcodeFormat FORMAT = BarcodeFormat.QR_CODE;
    private final int WIDTH = 256;
    private final int HEIGHT = 256;
    //private final String BUCKET_NAME = "romanz-myproj-bucket";
    private final String PNG_FORMAT = "png";
    //private final S3Client s3client;
    //private final S3Presigner s3presigner;

    public QrGenUtil(){
    }

    /***
     * This method returns a pre signed url to the resource in the S3 bucket.
     * @param longUrl - The target URL
     * @param shorten - Boolean that indicates wether to shorten the URL first (unimplemented now)
     * @return - bytes of the QR Image
     * @throws WriterException 
     * @throws IOException 
     * @throws Exception
     */
    public byte[] createQRImage(String longUrl, boolean shorten) throws Exception
    {
        if(!isValid(longUrl))
            throw new IllegalArgumentException("Bad URL");
        QRCodeWriter qrWriter = new QRCodeWriter();
        HashMap<EncodeHintType, Object> hints = 
            new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        
        try {
            //create image
            BitMatrix bitMatrix = qrWriter.encode(longUrl, FORMAT, WIDTH, HEIGHT, hints);
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            BufferedImage buffImg = MatrixToImageWriter.toBufferedImage(bitMatrix);
            ImageIO.write(buffImg,PNG_FORMAT,os);
            
            //create key: a HEX representation of the original URL
            //MessageDigest digest = MessageDigest.getInstance("MD5");
            //byte[] hashed = digest.digest(longUrl.getBytes(StandardCharsets.UTF_8));
            //String key = HexConverter.INSTANCE.builtInToHexString(hashed);

            // s3 stuff, maybe should use Strategy here and subsitute pre signel url generation
            //create a request object
            // Map<String,String> metadata = new HashMap<>();
            // metadata.put("Content-Type", "image/png");
            // PutObjectRequest putReq = PutObjectRequest.builder()
            //     .bucket(BUCKET_NAME)
            //     .key("images/"+ key)
            //     .metadata(metadata)
            //     .build();
                
            // s3client.putObject(
            //     putReq,
            //     RequestBody.fromBytes(os.toByteArray())
            // );
            // GetObjectRequest getRequest = GetObjectRequest.builder()
            //     .bucket(BUCKET_NAME)
            //     .key("images/" + key)
            //     .build();

            // GetObjectPresignRequest presignReq = GetObjectPresignRequest.builder()
            //     .signatureDuration(Duration.ofMinutes(5))
            //     .getObjectRequest(getRequest)
            //     .build();

            // PresignedGetObjectRequest presignedGetObjReq = 
            //     s3presigner.presignGetObject(presignReq);

            // String url = presignedGetObjReq.url().toString();
            return os.toByteArray();
        } 
        catch (WriterException | IOException e) {
            switch (e) {
                case WriterException we  -> {
                    throw we;
                    // log
                }
                case IOException ioe -> {
                    throw ioe;
                    // log
                }
                default -> {
                    throw new RuntimeException("Couldn't create QR Image");
                    // log
                }
            }
        }
    }

    private static boolean isValid(String url){
        try {
            // creating an object and immediately discarding it, replace with a proper test
            new URI(url);
            return true;
        } 
        catch (URISyntaxException e) {
            return false;
        }
    }
}
