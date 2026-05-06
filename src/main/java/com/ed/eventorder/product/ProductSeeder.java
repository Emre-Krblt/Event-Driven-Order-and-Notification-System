package com.ed.eventorder.product;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ProductSeeder implements CommandLineRunner {

	private final ProductRepository products;

	public ProductSeeder(ProductRepository products) {
		this.products = products;
	}

	@Override
	@Transactional
	public void run(String... args) {
		List<Product> samples = List.of(
				new Product("iPhone 15 Pro", new BigDecimal("999.00"), 45, true, "phone"),
				new Product("MacBook Air M2", new BigDecimal("1199.00"), 32, true, "laptop"),
				new Product("Sony WH-1000XM5", new BigDecimal("349.00"), 18, true, "headphones"),
				new Product("Apple Watch Series 9", new BigDecimal("399.00"), 28, true, "watch"),
				new Product("Bose SoundLink Flex", new BigDecimal("149.00"), 63, true, "speaker"));
		for (Product product : samples) {
			if (!products.existsByName(product.getName())) {
				products.save(product);
			}
		}
	}
}
