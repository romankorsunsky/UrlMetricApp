package dev.roma.kors.qrservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class QrserviceApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(QrserviceApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		app.run(args);
	}

}
