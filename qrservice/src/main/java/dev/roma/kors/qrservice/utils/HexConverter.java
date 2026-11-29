package dev.roma.kors.qrservice.utils;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;


public enum HexConverter {
    INSTANCE;
    
    private final static byte[] hexBytes = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);

    //  TOD0: need to test which method is faster and see number of created objects on heap
    //  to decide which to use.

    public String bytesToHexString(byte[] bytes){       //bytes = {0B.1011.1010}

        byte[] charsHex = new byte[bytes.length * 2];   // charHex = {_,_}

        for(int j = 0; j < bytes.length; j++){
            int b = 0xff & bytes[j];              // 
            charsHex[2 * j] = hexBytes[b >>> 4];
            charsHex[2 * j + 1] = hexBytes[b & 0xf];
        }

        return new String(charsHex, StandardCharsets.UTF_8);
    }

    public String builtInToHexString(byte[] bytes){
        return HexFormat.of().formatHex(bytes);
    }
}
