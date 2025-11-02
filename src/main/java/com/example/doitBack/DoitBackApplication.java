package com.example.doitBack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class DoitBackApplication {

	public static void main(String[] args) {
		SpringApplication.run(DoitBackApplication.class, args);
	}

}
