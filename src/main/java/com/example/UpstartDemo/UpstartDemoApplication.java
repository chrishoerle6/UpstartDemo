package com.example.UpstartDemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class UpstartDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(UpstartDemoApplication.class, args);
	}

}
