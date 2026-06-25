package com.niki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class NikiPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(NikiPlatformApplication.class, args);
	}

}
