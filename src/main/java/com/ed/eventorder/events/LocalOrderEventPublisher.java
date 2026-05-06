package com.ed.eventorder.events;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.ed.eventorder.order.CustomerOrder;
import com.ed.eventorder.notification.NotificationConsumerService;

@Component
@ConditionalOnProperty(name = "eventorder.kafka.enabled", havingValue = "false")
public class LocalOrderEventPublisher implements OrderEventPublisher {

	private final EventLogService eventLogs;
	private final NotificationConsumerService notificationConsumer;

	public LocalOrderEventPublisher(EventLogService eventLogs, NotificationConsumerService notificationConsumer) {
		this.eventLogs = eventLogs;
		this.notificationConsumer = notificationConsumer;
	}

	@Override
	public void publishOrderCreated(CustomerOrder order) {
		order.markEventPublished();
		eventLogs.record("Event Published", "orders.topic", order.getOrderNumber(), null, EventLogStatus.SUCCESS,
				"Order event published locally for tests/dev", order);
		notificationConsumer.process(OrderCreatedEvent.from(order));
	}
}
