package com.ed.eventorder.dashboard;

import java.io.Serializable;

public record DashboardStatsView(long totalProducts, long totalOrders, long pendingEvents, long completedOrders)
		implements Serializable {
}
