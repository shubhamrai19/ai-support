package com.ecommerce.support.ai;

import com.ecommerce.support.entity.Faq;
import com.ecommerce.support.entity.Order;
import com.ecommerce.support.entity.Product;
import com.ecommerce.support.security.SecurityUtils;
import com.ecommerce.support.repository.FaqRepository;
import com.ecommerce.support.repository.OrderRepository;
import com.ecommerce.support.repository.ProductRepository;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SupportTools {

	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;
	private final FaqRepository faqRepository;

	@Tool("Returns all orders for the currently authenticated customer with status, tracking, and items")
	public String getMyOrders() {
		Long userId = requireUserId();
		List<Order> orders = orderRepository.findByUserIdWithItems(userId);

		if (orders.isEmpty()) {
			return "No orders found for this customer.";
		}

		return orders.stream()
				.map(this::formatOrder)
				.collect(Collectors.joining("\n\n"));
	}

	@Tool("Returns detailed information for a specific order belonging to the current customer")
	public String getOrderDetails(Long orderId) {
		Long userId = requireUserId();
		Order order = orderRepository.findByIdAndUserIdWithItems(orderId, userId)
				.orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

		return formatOrder(order);
	}

	@Tool("Searches the product catalog by category and optional maximum price in INR for recommendations")
	public String searchProducts(String category, Double maxPrice) {
		BigDecimal max = maxPrice != null ? BigDecimal.valueOf(maxPrice) : null;
		List<Product> products = productRepository.searchProducts(category, max);

		if (products.isEmpty()) {
			return "No products found matching the criteria.";
		}

		return products.stream()
				.limit(5)
				.map(p -> String.format(
						"- %s (ID: %d, Category: %s, Price: ₹%s, Stock: %d) — %s",
						p.getName(), p.getId(), p.getCategory(), p.getPrice(), p.getStock(), p.getDescription()))
				.collect(Collectors.joining("\n"));
	}

	@Tool("Searches FAQ entries by keywords related to returns, refunds, shipping, or policies")
	public String searchFaq(String keywords) {
		List<Faq> faqs = faqRepository.searchByKeyword(keywords);

		if (faqs.isEmpty()) {
			return "No FAQ entries found for: " + keywords;
		}

		return faqs.stream()
				.map(f -> String.format("Q (%s): %s\nA: %s", f.getCategory(), f.getQuestion(), f.getAnswer()))
				.collect(Collectors.joining("\n\n"));
	}

	@Tool("Returns the standard return and refund policy summary")
	public String getReturnPolicy() {
		return faqRepository.findByCategoryIgnoreCase("returns").stream()
				.map(f -> f.getQuestion() + " — " + f.getAnswer())
				.collect(Collectors.joining("\n"));
	}

	private Long requireUserId() {
		Long userId = UserContext.getUserId();
		if (userId != null) {
			return userId;
		}
		try {
			return SecurityUtils.getCurrentUserId();
		} catch (IllegalStateException ex) {
			throw new IllegalStateException("No authenticated user in context");
		}
	}

	private String formatOrder(Order order) {
		String items = order.getItems().stream()
				.map(item -> item.getProduct().getName() + " x" + item.getQuantity())
				.collect(Collectors.joining(", "));

		return String.format(
				"Order #%d | Status: %s | Total: ₹%s | Tracking: %s | Expected delivery: %s | Items: %s",
				order.getId(),
				order.getStatus(),
				order.getTotalAmount(),
				order.getTrackingNumber() != null ? order.getTrackingNumber() : "N/A",
				order.getExpectedDelivery() != null ? order.getExpectedDelivery() : "N/A",
				items);
	}
}
