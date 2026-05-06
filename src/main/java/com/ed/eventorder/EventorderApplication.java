package com.ed.eventorder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class EventorderApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventorderApplication.class, args);
	}

}
