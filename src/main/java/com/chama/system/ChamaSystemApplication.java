package com.chama.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ChamaSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChamaSystemApplication.class, args);
	}

}
