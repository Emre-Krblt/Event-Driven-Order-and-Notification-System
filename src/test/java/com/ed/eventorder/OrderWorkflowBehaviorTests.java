package com.ed.eventorder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.ed.eventorder.events.OrderCreatedEvent;
import com.ed.eventorder.notification.NotificationConsumerService;
import com.ed.eventorder.order.CustomerOrder;
import com.ed.eventorder.order.CustomerOrderRepository;
import com.ed.eventorder.order.OrderStatus;
import com.ed.eventorder.product.Product;
import com.ed.eventorder.product.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class OrderWorkflowBehaviorTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private CustomerOrderRepository orders;

	@Autowired
	private ProductRepository products;

	@Autowired
	private NotificationConsumerService notificationConsumer;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void validOrderDecrementsStockProcessesNotificationAndUpdatesDashboardData() throws Exception {
		Long productId = productId("iPhone 15 Pro");

		mvc.perform(post("/api/orders")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"userId":"USR-1001","productId":%d,"quantity":2}
						""".formatted(productId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.orderNumber", containsString("ORD-")))
			.andExpect(jsonPath("$.userId").value("USR-1001"))
			.andExpect(jsonPath("$.totalAmount").value(1998.00))
			.andExpect(jsonPath("$.status").value("NOTIFICATION_SENT"));

		mvc.perform(get("/api/products"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.name == 'iPhone 15 Pro')].stock", hasItem(43)));

		mvc.perform(get("/api/orders/recent"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].userId").value("USR-1001"))
			.andExpect(jsonPath("$[0].status").value("NOTIFICATION_SENT"));

		mvc.perform(get("/api/events/recent"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
			.andExpect(jsonPath("$[*].eventType", hasItem("Event Published")))
			.andExpect(jsonPath("$[*].eventType", hasItem("Consumer Received")))
			.andExpect(jsonPath("$[*].eventType", hasItem("Order Processed")));

		mvc.perform(get("/api/dashboard/stats"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalOrders", greaterThanOrEqualTo(1)))
			.andExpect(jsonPath("$.completedOrders", greaterThanOrEqualTo(1)));
	}

	@Test
	void insufficientStockIsRejectedWithoutCreatingAnOrder() throws Exception {
		Long productId = productId("Sony WH-1000XM5");
		int orderCountBefore = totalOrders();

		mvc.perform(post("/api/orders")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"userId":"USR-2001","productId":%d,"quantity":999}
						""".formatted(productId)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message", containsString("has only")));

		mvc.perform(get("/api/products"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.name == 'Sony WH-1000XM5')].stock", hasItem(18)));

		mvc.perform(get("/api/dashboard/stats"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalOrders", is(orderCountBefore)));
	}

	@Test
	void kafkaConsumerJsonBoundaryPersistsFinalNotificationStatus() throws Exception {
		Product product = products.findAll()
			.stream()
			.filter(candidate -> candidate.getName().equals("Bose SoundLink Flex"))
			.findFirst()
			.orElseThrow();
		CustomerOrder order = orders.save(new CustomerOrder("ORD-CONSUME-" + System.nanoTime(), "USR-CONSUME",
				product, 1, new BigDecimal("149.00")));

		notificationConsumer.consume(objectMapper.writeValueAsString(new OrderCreatedEvent(order.getOrderNumber(),
				order.getUserId(), product.getId(), product.getName(), order.getQuantity(), order.getTotalAmount(),
				order.getCreatedAt())));

		CustomerOrder processed = orders.findByOrderNumber(order.getOrderNumber()).orElseThrow();
		assertThat(processed.getStatus()).isEqualTo(OrderStatus.NOTIFICATION_SENT);
	}

	private Long productId(String name) throws Exception {
		String json = mvc.perform(get("/api/products"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		String marker = "\"name\":\"" + name + "\"";
		int nameIndex = json.indexOf(marker);
		int idIndex = json.lastIndexOf("\"id\":", nameIndex);
		int commaIndex = json.indexOf(",", idIndex);
		return Long.parseLong(json.substring(idIndex + 5, commaIndex));
	}

	private int totalOrders() throws Exception {
		String json = mvc.perform(get("/api/dashboard/stats"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		String marker = "\"totalOrders\":";
		int index = json.indexOf(marker);
		int end = json.indexOf(",", index);
		return Integer.parseInt(json.substring(index + marker.length(), end));
	}
}
