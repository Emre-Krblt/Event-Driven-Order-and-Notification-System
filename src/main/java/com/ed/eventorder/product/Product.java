package com.ed.eventorder.product;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String name;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	@Column(nullable = false)
	private int stock;

	@Column(nullable = false)
	private boolean active;

	@Column(nullable = false)
	private String icon;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected Product() {
	}

	public Product(String name, BigDecimal price, int stock, boolean active, String icon) {
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.active = active;
		this.icon = icon;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public int getStock() {
		return stock;
	}

	public boolean isActive() {
		return active;
	}

	public String getIcon() {
		return icon;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void decrementStock(int quantity) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("Quantity must be greater than zero");
		}
		if (stock < quantity) {
			throw new InsufficientStockException(name + " has only " + stock + " items in stock");
		}
		stock -= quantity;
	}
}
