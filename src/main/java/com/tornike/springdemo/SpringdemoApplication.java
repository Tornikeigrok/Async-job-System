package com.tornike.springdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;

@EnableAsync
@SpringBootApplication
@EnableScheduling
public class SpringdemoApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringdemoApplication.class, args);
	}

}