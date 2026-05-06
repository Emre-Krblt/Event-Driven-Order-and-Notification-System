package com.ed.eventorder.product;

import java.io.Serializable;
import java.math.BigDecimal;

public record ProductView(Long id, String name, BigDecimal price, int stock, boolean active, String icon)
		implements Serializable {

	public static ProductView from(Product product) {
		return new ProductView(product.getId(), product.getName(), product.getPrice(), product.getStock(),
				product.isActive(), product.getIcon());
	}
}
