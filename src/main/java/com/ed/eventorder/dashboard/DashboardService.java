package com.ed.eventorder.dashboard;

import java.sql.Connection;
import java.util.List;

import javax.sql.DataSource;

import org.apache.kafka.clients.admin.AdminClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ed.eventorder.events.EventLogService;
import com.ed.eventorder.events.EventLogView;
import com.ed.eventorder.order.OrderService;
import com.ed.eventorder.order.OrderView;
import com.ed.eventorder.product.ProductCatalogService;
import com.ed.eventorder.product.ProductView;

@Service
public class DashboardService {

	private final ProductCatalogService products;
	private final OrderService orders;
	private final EventLogService eventLogs;
	private final DataSource dataSource;
	private final RedisConnectionFactory redis;
	private final KafkaAdmin kafkaAdmin;
	private final boolean kafkaEnabled;
	private final boolean redisEnabled;

	public DashboardService(ProductCatalogService products, OrderService orders, EventLogService eventLogs,
			DataSource dataSource, RedisConnectionFactory redis, KafkaAdmin kafkaAdmin,
			@Value("${eventorder.kafka.enabled:true}") boolean kafkaEnabled,
			@Value("${eventorder.redis.enabled:true}") boolean redisEnabled) {
		this.products = products;
		this.orders = orders;
		this.eventLogs = eventLogs;
		this.dataSource = dataSource;
		this.redis = redis;
		this.kafkaAdmin = kafkaAdmin;
		this.kafkaEnabled = kafkaEnabled;
		this.redisEnabled = redisEnabled;
	}

	@Transactional(readOnly = true)
	public DashboardView dashboard() {
		return new DashboardView(stats(), health(), products.activeProducts(), orders.recentOrders(),
				eventLogs.recentLogs());
	}

	@Transactional(readOnly = true)
	@Cacheable(cacheNames = "dashboardStats")
	public DashboardStatsView stats() {
		return new DashboardStatsView(products.totalProducts(), orders.totalOrders(), eventLogs.pendingEvents(),
				orders.notificationSentOrders());
	}

	@Transactional(readOnly = true)
	public List<ProductView> products() {
		return products.activeProducts();
	}

	@Transactional(readOnly = true)
	public List<OrderView> recentOrders() {
		return orders.recentOrders();
	}

	@Transactional(readOnly = true)
	public List<EventLogView> recentEventLogs() {
		return eventLogs.recentLogs();
	}

	public HealthSnapshotView health() {
		return new HealthSnapshotView("Online", kafkaStatus(), redisStatus(), postgresStatus());
	}

	private String postgresStatus() {
		try (Connection connection = dataSource.getConnection()) {
			return connection.isValid(1) ? "Connected" : "Unavailable";
		}
		catch (Exception ex) {
			return "Unavailable";
		}
	}

	private String redisStatus() {
		if (!redisEnabled) {
			return "Disabled";
		}
		try (var connection = redis.getConnection()) {
			return connection.ping() != null ? "Active" : "Unavailable";
		}
		catch (Exception ex) {
			return "Unavailable";
		}
	}

	private String kafkaStatus() {
		if (!kafkaEnabled) {
			return "Disabled";
		}
		try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
			client.describeCluster().clusterId().get();
			return "Connected";
		}
		catch (Exception ex) {
			return "Unavailable";
		}
	}
}
