package com.ed.eventorder.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
		@NotBlank(message = "User ID is required") String userId,
		@NotNull(message = "Product is required") Long productId,
		@Min(value = 1, message = "Quantity must be at least 1") int quantity) {
}
