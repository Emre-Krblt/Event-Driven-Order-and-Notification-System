package com.ed.eventorder.order;

import java.math.BigDecimal;
import java.time.Instant;

import com.ed.eventorder.product.Product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String orderNumber;

	@Column(nullable = false)
	private String userId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id")
	private Product product;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal totalAmount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OrderStatus status;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected CustomerOrder() {
	}

	public CustomerOrder(String orderNumber, String userId, Product product, int quantity, BigDecimal totalAmount) {
		this.orderNumber = orderNumber;
		this.userId = userId;
		this.product = product;
		this.quantity = quantity;
		this.totalAmount = totalAmount;
		this.status = OrderStatus.CREATED;
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

	public Long getId() {
		return id;
	}

	public String getOrderNumber() {
		return orderNumber;
	}

	public String getUserId() {
		return userId;
	}

	public Product getProduct() {
		return product;
	}

	public int getQuantity() {
		return quantity;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void markEventPublished() {
		this.status = OrderStatus.EVENT_PUBLISHED;
		this.updatedAt = Instant.now();
	}

	public void markNotificationSent() {
		this.status = OrderStatus.NOTIFICATION_SENT;
		this.updatedAt = Instant.now();
	}

	public void markFailed() {
		this.status = OrderStatus.FAILED;
		this.updatedAt = Instant.now();
	}
}
