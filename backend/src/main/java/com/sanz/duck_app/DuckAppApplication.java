package com.sanz.duck_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DuckAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(DuckAppApplication.class, args);
	}

}
