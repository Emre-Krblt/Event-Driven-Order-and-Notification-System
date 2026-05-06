package com.ed.eventorder.order;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

	List<CustomerOrder> findTop8ByOrderByCreatedAtDesc();

	Optional<CustomerOrder> findByOrderNumber(String orderNumber);

	long countByStatus(OrderStatus status);

	@Modifying
	@Query("""
			update CustomerOrder order
			set order.status = com.ed.eventorder.order.OrderStatus.EVENT_PUBLISHED,
				order.updatedAt = :updatedAt
			where order.orderNumber = :orderNumber
				and order.status = com.ed.eventorder.order.OrderStatus.CREATED
			""")
	int markEventPublishedIfCreated(@Param("orderNumber") String orderNumber, @Param("updatedAt") Instant updatedAt);
}
