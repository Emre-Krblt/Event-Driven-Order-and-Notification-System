package com.ed.eventorder.order;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderView(String orderNumber, String userId, String productName, int quantity, BigDecimal totalAmount,
		OrderStatus status, Instant createdAt) {

	public static OrderView from(CustomerOrder order) {
		return new OrderView(order.getOrderNumber(), order.getUserId(), order.getProduct().getName(),
				order.getQuantity(), order.getTotalAmount(), order.getStatus(), order.getCreatedAt());
	}
}
