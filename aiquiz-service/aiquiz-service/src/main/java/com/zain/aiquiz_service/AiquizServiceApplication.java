package com.zain.aiquiz_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class AiquizServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiquizServiceApplication.class, args);
	}
}
