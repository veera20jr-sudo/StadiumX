package com.stadiumx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class StadiumXApplication {

	public static void main(String[] args) {
		SpringApplication.run(StadiumXApplication.class, args);
	}

}
