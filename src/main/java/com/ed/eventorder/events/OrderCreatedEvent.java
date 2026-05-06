package com.ed.eventorder.events;

import java.math.BigDecimal;
import java.time.Instant;

import com.ed.eventorder.order.CustomerOrder;

public record OrderCreatedEvent(String orderNumber, String userId, Long productId, String productName, int quantity,
		BigDecimal totalAmount, Instant createdAt) {

	public static OrderCreatedEvent from(CustomerOrder order) {
		return new OrderCreatedEvent(order.getOrderNumber(), order.getUserId(), order.getProduct().getId(),
				order.getProduct().getName(), order.getQuantity(), order.getTotalAmount(), order.getCreatedAt());
	}
}
