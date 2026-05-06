package com.ed.eventorder;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DashboardBehaviorTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void dashboardShowsSeededProductsAndRealSummaryCounts() throws Exception {
		mvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Event Order Dashboard")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("iPhone 15 Pro")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Total Products")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Create Order")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Recent Orders")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Event Flow")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Kafka Event Logs")));

		mvc.perform(get("/api/products"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))))
			.andExpect(jsonPath("$[0].name").exists())
			.andExpect(jsonPath("$[0].price").exists())
			.andExpect(jsonPath("$[0].stock").exists());

		mvc.perform(get("/api/dashboard/stats"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalProducts", greaterThanOrEqualTo(5)))
			.andExpect(jsonPath("$.totalOrders").value(0));
	}

	@Test
	void healthSnapshotExposesInfrastructureStatusForDashboardPills() throws Exception {
		mvc.perform(get("/api/dashboard/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.api").value("Online"))
			.andExpect(jsonPath("$.kafka").exists())
			.andExpect(jsonPath("$.redis").exists())
			.andExpect(jsonPath("$.postgres").exists());
	}
}
