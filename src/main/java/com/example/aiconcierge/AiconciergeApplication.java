package com.example.aiconcierge;

import com.example.aiconcierge.configuration.CohereConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CohereConfig.class)
public class AiconciergeApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiconciergeApplication.class, args);
	}

}
