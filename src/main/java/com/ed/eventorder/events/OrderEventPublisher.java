package com.ed.eventorder.events;

import com.ed.eventorder.order.CustomerOrder;

public interface OrderEventPublisher {

	void publishOrderCreated(CustomerOrder order);
}
