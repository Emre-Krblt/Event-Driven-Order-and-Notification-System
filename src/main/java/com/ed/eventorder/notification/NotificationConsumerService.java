package com.ed.eventorder.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ed.eventorder.events.EventLogService;
import com.ed.eventorder.events.EventLogStatus;
import com.ed.eventorder.events.OrderCreatedEvent;
import com.ed.eventorder.order.CustomerOrder;
import com.ed.eventorder.order.CustomerOrderRepository;

@Service
public class NotificationConsumerService {

	private static final String CONSUMER_GROUP = "eventorder-notification-consumer";
	private static final String DASHBOARD_STATS_CACHE = "dashboardStats";
	private static final String NOTIFICATION_CHANNEL = "IN_APP";
	private static final String NOTIFICATION_STATUS = "SENT";

	private final CustomerOrderRepository orders;
	private final NotificationRepository notifications;
	private final EventLogService eventLogs;
	private final ObjectMapper objectMapper;
	private final TransactionTemplate transactionTemplate;
	private final CacheManager cacheManager;
	private final String topicName;

	public NotificationConsumerService(CustomerOrderRepository orders, NotificationRepository notifications,
			EventLogService eventLogs, ObjectMapper objectMapper, TransactionTemplate transactionTemplate,
			CacheManager cacheManager,
			@Value("${eventorder.kafka.order-created-topic:orders.topic}") String topicName) {
		this.orders = orders;
		this.notifications = notifications;
		this.eventLogs = eventLogs;
		this.objectMapper = objectMapper;
		this.transactionTemplate = transactionTemplate;
		this.cacheManager = cacheManager;
		this.topicName = topicName;
	}

	@KafkaListener(topics = "${eventorder.kafka.order-created-topic:orders.topic}", groupId = "${spring.kafka.consumer.group-id:eventorder-notification-consumer}", autoStartup = "${eventorder.kafka.enabled:true}")
	public void consume(String payload) throws Exception {
		process(objectMapper.readValue(payload, OrderCreatedEvent.class));
	}

	public void process(OrderCreatedEvent event) {
		transactionTemplate.executeWithoutResult(status -> processInTransaction(event));
		clearDashboardStats();
	}

	private void processInTransaction(OrderCreatedEvent event) {
		CustomerOrder order = orders.findByOrderNumber(event.orderNumber())
			.orElseThrow(() -> new IllegalArgumentException("Order not found: " + event.orderNumber()));
		eventLogs.record("Consumer Received", topicName, event.orderNumber(), CONSUMER_GROUP,
				EventLogStatus.SUCCESS, "Consumer received order event", order);
		notifications.save(notificationFor(order, event));
		order.markNotificationSent();
		eventLogs.record("Order Processed", topicName, event.orderNumber(), CONSUMER_GROUP,
				EventLogStatus.SUCCESS, "Notification record created", order);
	}

	private NotificationRecord notificationFor(CustomerOrder order, OrderCreatedEvent event) {
		return new NotificationRecord(order, event.userId(), NOTIFICATION_CHANNEL,
				"Order " + event.orderNumber() + " notification persisted", NOTIFICATION_STATUS);
	}

	private void clearDashboardStats() {
		Cache cache = cacheManager.getCache(DASHBOARD_STATS_CACHE);
		if (cache != null) {
			cache.clear();
		}
	}
}
