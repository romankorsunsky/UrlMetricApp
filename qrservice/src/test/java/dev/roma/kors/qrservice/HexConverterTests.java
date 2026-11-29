package dev.roma.kors.qrservice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import dev.roma.kors.qrservice.utils.HexConverter;

@SpringBootTest
public class HexConverterTests {
    
    @Test
    public void stringEncodingProperlyTest(){
        byte[] bytes = {(byte) 0b10111010};

        String expected = HexConverter.INSTANCE.builtInToHexString(bytes);

        System.out.println("EXPECTED: " + expected);
        String result = HexConverter.INSTANCE.bytesToHexString(bytes);
        assertEquals(expected.toLowerCase(),result);
    }
}
