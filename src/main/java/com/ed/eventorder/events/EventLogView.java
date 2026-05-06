package com.ed.eventorder.events;

import java.time.Instant;

public record EventLogView(Instant timestamp, String level, String eventType, String topic, String key,
		String consumerGroup, EventLogStatus status, String message) {

	public static EventLogView from(EventLog eventLog) {
		String level = eventLog.getStatus() == EventLogStatus.FAILED ? "ERROR" : "INFO";
		return new EventLogView(eventLog.getCreatedAt(), level, eventLog.getEventType(), eventLog.getTopicName(),
				eventLog.getEventKey(), eventLog.getConsumerGroup(), eventLog.getStatus(), eventLog.getMessage());
	}
}
