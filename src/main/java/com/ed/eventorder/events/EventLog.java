package com.ed.eventorder.events;

import java.time.Instant;

import com.ed.eventorder.order.CustomerOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "event_logs")
public class EventLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String eventType;

	private String topicName;

	private String eventKey;

	private String consumerGroup;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EventLogStatus status;

	@Column(nullable = false, length = 700)
	private String message;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id")
	private CustomerOrder order;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected EventLog() {
	}

	public EventLog(String eventType, String topicName, String eventKey, String consumerGroup, EventLogStatus status,
			String message, CustomerOrder order) {
		this.eventType = eventType;
		this.topicName = topicName;
		this.eventKey = eventKey;
		this.consumerGroup = consumerGroup;
		this.status = status;
		this.message = message;
		this.order = order;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getEventType() {
		return eventType;
	}

	public String getTopicName() {
		return topicName;
	}

	public String getEventKey() {
		return eventKey;
	}

	public String getConsumerGroup() {
		return consumerGroup;
	}

	public EventLogStatus getStatus() {
		return status;
	}

	public String getMessage() {
		return message;
	}

	public CustomerOrder getOrder() {
		return order;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
