package com.ed.eventorder.events;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ed.eventorder.order.CustomerOrder;

@Service
public class EventLogService {

	private final EventLogRepository eventLogs;

	public EventLogService(EventLogRepository eventLogs) {
		this.eventLogs = eventLogs;
	}

	@Transactional
	public void record(String eventType, String topicName, String eventKey, String consumerGroup,
			EventLogStatus status, String message, CustomerOrder order) {
		eventLogs.save(new EventLog(eventType, topicName, eventKey, consumerGroup, status, message, order));
	}

	@Transactional(readOnly = true)
	public List<EventLogView> recentLogs() {
		return eventLogs.findTop12ByOrderByCreatedAtDesc().stream().map(EventLogView::from).toList();
	}

	@Transactional(readOnly = true)
	public long pendingEvents() {
		return eventLogs.countByStatus(EventLogStatus.PENDING);
	}
}
