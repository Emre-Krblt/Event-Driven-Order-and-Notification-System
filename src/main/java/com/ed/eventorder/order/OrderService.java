package com.ed.eventorder.order;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.ed.eventorder.events.OrderEventPublisher;
import com.ed.eventorder.product.Product;
import com.ed.eventorder.product.ProductCatalogService;

@Service
public class OrderService {

	private final ProductCatalogService productCatalog;
	private final CustomerOrderRepository orders;
	private final OrderNumberGenerator orderNumbers;
	private final OrderEventPublisher eventPublisher;
	private final boolean kafkaEnabled;

	public OrderService(ProductCatalogService productCatalog, CustomerOrderRepository orders,
			OrderNumberGenerator orderNumbers, OrderEventPublisher eventPublisher,
			@Value("${eventorder.kafka.enabled:true}") boolean kafkaEnabled) {
		this.productCatalog = productCatalog;
		this.orders = orders;
		this.orderNumbers = orderNumbers;
		this.eventPublisher = eventPublisher;
		this.kafkaEnabled = kafkaEnabled;
	}

	@Transactional
	@CacheEvict(cacheNames = "dashboardStats", allEntries = true)
	public OrderView create(CreateOrderRequest request) {
		Product product = productCatalog.decrementStock(request.productId(), request.quantity());
		BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(request.quantity()));
		CustomerOrder order = orders.save(new CustomerOrder(orderNumbers.next(), request.userId(), product,
				request.quantity(), total));
		publishOrderCreated(order);
		return OrderView.from(order);
	}

	private void publishOrderCreated(CustomerOrder order) {
		if (!kafkaEnabled || !TransactionSynchronizationManager.isSynchronizationActive()) {
			eventPublisher.publishOrderCreated(order);
			return;
		}

		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				eventPublisher.publishOrderCreated(order);
			}
		});
	}

	@Transactional(readOnly = true)
	public List<OrderView> recentOrders() {
		return orders.findTop8ByOrderByCreatedAtDesc().stream().map(OrderView::from).toList();
	}

	@Transactional(readOnly = true)
	public long totalOrders() {
		return orders.count();
	}

	@Transactional(readOnly = true)
	public long notificationSentOrders() {
		return orders.countByStatus(OrderStatus.NOTIFICATION_SENT);
	}
}
