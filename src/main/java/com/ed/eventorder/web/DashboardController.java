package com.ed.eventorder.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ed.eventorder.dashboard.DashboardService;
import com.ed.eventorder.order.CreateOrderRequest;
import com.ed.eventorder.order.OrderService;

import jakarta.validation.Valid;

@Controller
public class DashboardController {

	private final DashboardService dashboard;
	private final OrderService orders;

	public DashboardController(DashboardService dashboard, OrderService orders) {
		this.dashboard = dashboard;
		this.orders = orders;
	}

	@GetMapping({ "/", "/dashboard" })
	public String index(Model model) {
		model.addAttribute("dashboard", dashboard.dashboard());
		if (!model.containsAttribute("createOrderRequest")) {
			model.addAttribute("createOrderRequest", new CreateOrderRequest("", null, 1));
		}
		return "dashboard/index";
	}

	@PostMapping("/orders")
	public String createOrder(@Valid @ModelAttribute CreateOrderRequest request, BindingResult binding,
			RedirectAttributes redirectAttributes) {
		if (binding.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage", binding.getAllErrors().get(0).getDefaultMessage());
			return "redirect:/dashboard";
		}
		try {
			redirectAttributes.addFlashAttribute("successMessage",
					"Order " + orders.create(request).orderNumber() + " created");
		}
		catch (RuntimeException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/dashboard";
	}
}
