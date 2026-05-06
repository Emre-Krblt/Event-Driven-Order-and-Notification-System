package com.ed.eventorder.web;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ed.eventorder.dashboard.DashboardService;
import com.ed.eventorder.dashboard.DashboardStatsView;
import com.ed.eventorder.dashboard.HealthSnapshotView;
import com.ed.eventorder.events.EventLogView;
import com.ed.eventorder.order.CreateOrderRequest;
import com.ed.eventorder.order.OrderService;
import com.ed.eventorder.order.OrderView;
import com.ed.eventorder.product.ProductView;

import jakarta.validation.Valid;

@Validated
@RestController
public class ApiController {

	private final DashboardService dashboard;
	private final OrderService orders;

	public ApiController(DashboardService dashboard, OrderService orders) {
		this.dashboard = dashboard;
		this.orders = orders;
	}

	@GetMapping("/api/products")
	public List<ProductView> products() {
		return dashboard.products();
	}

	@PostMapping("/api/orders")
	public OrderView createOrder(@Valid @RequestBody CreateOrderRequest request) {
		return orders.create(request);
	}

	@GetMapping("/api/orders/recent")
	public List<OrderView> recentOrders() {
		return dashboard.recentOrders();
	}

	@GetMapping("/api/events/recent")
	public List<EventLogView> recentEvents() {
		return dashboard.recentEventLogs();
	}

	@GetMapping("/api/dashboard/stats")
	public DashboardStatsView stats() {
		return dashboard.stats();
	}

	@GetMapping("/api/dashboard/health")
	public HealthSnapshotView health() {
		return dashboard.health();
	}
}
