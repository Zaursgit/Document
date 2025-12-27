package com.zaurdadasov.starter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;



@ComponentScan(basePackages = "com.zaurdadasov")
@EntityScan(basePackages = "com.zaurdadasov")
@EnableJpaRepositories(basePackages = "com.zaurdadasov")
@EnableMongoRepositories(basePackages = "com.zaurdadasov")
@SpringBootApplication
public class MyCvApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyCvApplication.class, args);
	}

}
