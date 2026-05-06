package com.ed.eventorder.events;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ed.eventorder.order.CustomerOrder;
import com.ed.eventorder.order.CustomerOrderRepository;

@Component
@ConditionalOnProperty(name = "eventorder.kafka.enabled", havingValue = "true")
public class KafkaOrderEventPublisher implements OrderEventPublisher {

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final ObjectMapper objectMapper;
	private final CustomerOrderRepository orders;
	private final EventLogService eventLogs;
	private final String topicName;

	public KafkaOrderEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper,
			CustomerOrderRepository orders, EventLogService eventLogs,
			@Value("${eventorder.kafka.order-created-topic:orders.topic}") String topicName) {
		this.kafkaTemplate = kafkaTemplate;
		this.objectMapper = objectMapper;
		this.orders = orders;
		this.eventLogs = eventLogs;
		this.topicName = topicName;
	}

	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void publishOrderCreated(CustomerOrder order) {
		String orderNumber = order.getOrderNumber();
		CustomerOrder managedOrder = orders.findByOrderNumber(orderNumber).orElse(order);
		OrderCreatedEvent event = OrderCreatedEvent.from(managedOrder);
		try {
			kafkaTemplate.send(topicName, orderNumber, objectMapper.writeValueAsString(event)).get();
			orders.markEventPublishedIfCreated(orderNumber, Instant.now());
			eventLogs.record("Event Published", topicName, orderNumber, null, EventLogStatus.SUCCESS,
					"Order event published", managedOrder);
		}
		catch (Exception ex) {
			managedOrder.markFailed();
			eventLogs.record("Event Publish Failed", topicName, orderNumber, null, EventLogStatus.FAILED,
					ex.getMessage(), managedOrder);
		}
	}
}
