package dev.kors.roma.urlservice.utils;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class Base62Codec {

    // 10 -> 'J' ==> 'J' -> 10
    private static final char[] ENCODE_TABLE = {
        'A','B','C','D','E','F','G','H','I','J','K','L','M',
        'N','O','P','Q','R','S','T','U','V','W','X','Y','Z',
        'a','b','c','d','e','f','g','h','i','j','k','l','m',
        'n','o','p','q','r','s','t','u','v','w','x','y','z',
        '0','1','2','3','4','5','6','7','8','9',
    };

    private static final BigInteger BASE_BIGINT;
    private static final byte[] DECODE_TABLE = {
        -1,-1,-1,-1,-1,-1,-1,-1,-1,-1,/* */-1,-1,-1,-1,-1,-1,-1,-1,-1,-1, // 0  -  9, 10 - 19
        -1,-1,-1,-1,-1,-1,-1,-1,-1,-1,/* */-1,-1,-1,-1,-1,-1,-1,-1,-1,-1, // 20 - 29, 30 - 39
        -1,-1,-1,-1,-1,-1,-1,-1,52,53,/* */54,55,56,57,58,59,60,61,-1,-1, // 40 - 49, 50 - 59
        -1,-1,-1,-1,-1, 0, 1, 2, 3, 4,/* */ 5, 6, 7, 8, 9,10,11,12,13,14, // 60 - 69, 70 - 79
        15,16,17,18,19,20,21,22,23,24,/* */25,-1,-1,-1,-1,-1,-1,26,27,28, // 80 - 89, 90 - 99
        29,30,31,32,33,34,35,36,37,38,/* */39,40,41,42,43,44,45,46,47,48, //100 -109,110 -119
        49,50,51 //120 -122
    };

    static{
        var arr = ByteBuffer.allocate(4).putInt(62).array();
        BASE_BIGINT = new BigInteger(1,arr);
    }
    
    /**
     * Encodes UUID to Base62 string
     * @param id  the UUID
     * @return Base62 encoded string.
     */
    public static String encode(UUID id){
        if(id == null){
            throw new NullPointerException();
        }
        char[] chars = new char[27];
        BigInteger num = new BigInteger(1,bytesFromUUID(id));
        BigInteger[] arr = new BigInteger[2];
        arr[0] = num;

        int i = 0;
        do{
            arr = arr[0].divideAndRemainder(BASE_BIGINT);
            var remainder = arr[1];
            chars[26-i] = ENCODE_TABLE[remainder.intValue()];
            i++;
        } while(arr[0].compareTo(BigInteger.ZERO) > 0);

        return new String(chars,27-i,i);
    }

    private static byte[] bytesFromUUID(UUID id){
        byte[] byteArray = new byte[16];
        long msbs = id.getMostSignificantBits();
        long lsbs = id.getLeastSignificantBits();
        for (int i = 0; i < 8; i++){
            byteArray[i] = (byte)((msbs >>> ((7-i) * 8)) & 0xff);
            byteArray[i + 8] = (byte) ((lsbs >>> ((7-i) * 8)) & 0xff);
        }
        return byteArray;
    }

    /**
     * Decodes a Base62 encoded string to the corresponding UUID
     * @param key
     * @return
     */
    public static UUID decode(String key){
        if(key == null){
            throw new NullPointerException();
        }
        if(!key.matches("[0-9a-zA-Z]+")){
            throw new IllegalArgumentException();
        }
        int i = 0,val;
        BigInteger total = BigInteger.ZERO;
        while(i < key.length()){
            val = DECODE_TABLE[key.charAt(i)];
            total = BASE_BIGINT.multiply(total).add(BigInteger.valueOf(val));
            i++;
        }
        byte[] numAsBytes = total.toByteArray();
        byte[] paddedBytes = new byte[16];
        if(numAsBytes.length >= 16){
            System.arraycopy(numAsBytes, numAsBytes.length - 16, paddedBytes, 0, 16);
        }
        else{
            System.arraycopy(numAsBytes, 0, paddedBytes, 16-numAsBytes.length, numAsBytes.length);
        }
        var byteBuffer = ByteBuffer.wrap(paddedBytes);
        return new UUID(byteBuffer.getLong(),byteBuffer.getLong());
    }
}
