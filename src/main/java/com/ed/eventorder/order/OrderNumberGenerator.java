package com.ed.eventorder.order;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Component;

@Component
public class OrderNumberGenerator {

	private static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HHmmssSSS");

	public String next() {
		return "ORD-" + LocalDate.now().format(DATE) + "-" + LocalDateTime.now().format(TIME) + "-"
				+ ThreadLocalRandom.current().nextInt(100, 1000);
	}
}
