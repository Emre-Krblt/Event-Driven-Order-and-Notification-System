package com.ed.eventorder.dashboard;

import java.util.List;

import com.ed.eventorder.events.EventLogView;
import com.ed.eventorder.order.OrderView;
import com.ed.eventorder.product.ProductView;

public record DashboardView(DashboardStatsView stats, HealthSnapshotView health, List<ProductView> products,
		List<OrderView> recentOrders, List<EventLogView> eventLogs) {
}
