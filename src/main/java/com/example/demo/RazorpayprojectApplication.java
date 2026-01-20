package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication(scanBasePackages = {"com.example.demo", "com.example.ecommerce"})
@EnableMongoRepositories(basePackages = "com.example.ecommerce.repository")
public class RazorpayprojectApplication {

	public static void main(String[] args) {
		SpringApplication.run(RazorpayprojectApplication.class, args);
	}

}
