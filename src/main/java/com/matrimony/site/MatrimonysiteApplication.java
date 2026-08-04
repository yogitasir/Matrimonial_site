package com.matrimony.site;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MatrimonysiteApplication {

	public static void main(String[] args) {
		SpringApplication.run(MatrimonysiteApplication.class, args);
	}

}
