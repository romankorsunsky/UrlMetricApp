package dev.kors.roma.urlservice;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import dev.kors.roma.urlservice.utils.Base62Codec;

@SpringBootTest(classes = Base62Codec.class)
class CodecTests {

	private final static Logger logger = LoggerFactory.getLogger(CodecTests.class);

	@Test
	void uuidEncodedAndDecodedProperly(){
		UUID originalUUID = UUID.randomUUID();
		logger.info("original UUID :{}", originalUUID.toString());
		UUID decodedUUID = Base62Codec.decode(Base62Codec.encode(originalUUID));
		logger.info("original UUID: {}", decodedUUID.toString());
		assertEquals(originalUUID.toString(),decodedUUID.toString());
	}
	
}
