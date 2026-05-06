package com.ed.eventorder.product;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductCatalogService {

	private final ProductRepository products;

	public ProductCatalogService(ProductRepository products) {
		this.products = products;
	}

	@Transactional(readOnly = true)
	@Cacheable(cacheNames = "activeProducts")
	public List<ProductView> activeProducts() {
		return products.findByActiveTrueOrderByNameAsc().stream().map(ProductView::from).toList();
	}

	@Transactional
	@CacheEvict(cacheNames = { "activeProducts", "dashboardStats" }, allEntries = true)
	public Product decrementStock(Long productId, int quantity) {
		Product product = products.findByIdForUpdate(productId)
			.orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
		if (!product.isActive()) {
			throw new ProductNotFoundException("Product is not active: " + productId);
		}
		product.decrementStock(quantity);
		return product;
	}

	@Transactional(readOnly = true)
	public long totalProducts() {
		return products.count();
	}
}
