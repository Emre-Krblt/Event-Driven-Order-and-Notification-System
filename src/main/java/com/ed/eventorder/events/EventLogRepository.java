package com.ed.eventorder.events;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventLogRepository extends JpaRepository<EventLog, Long> {

	List<EventLog> findTop12ByOrderByCreatedAtDesc();

	long countByStatus(EventLogStatus status);
}
