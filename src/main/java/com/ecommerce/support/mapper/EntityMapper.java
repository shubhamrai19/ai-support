package com.ecommerce.support.mapper;

import com.ecommerce.support.dto.response.FaqResponse;
import com.ecommerce.support.dto.response.OrderItemResponse;
import com.ecommerce.support.dto.response.OrderResponse;
import com.ecommerce.support.dto.response.ProductResponse;
import com.ecommerce.support.entity.Faq;
import com.ecommerce.support.entity.Order;
import com.ecommerce.support.entity.OrderItem;
import com.ecommerce.support.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EntityMapper {

	public ProductResponse toProductResponse(Product product) {
		return ProductResponse.builder()
				.id(product.getId())
				.name(product.getName())
				.description(product.getDescription())
				.category(product.getCategory())
				.price(product.getPrice())
				.stock(product.getStock())
				.build();
	}

	public List<ProductResponse> toProductResponses(List<Product> products) {
		return products.stream().map(this::toProductResponse).toList();
	}

	public FaqResponse toFaqResponse(Faq faq) {
		return FaqResponse.builder()
				.id(faq.getId())
				.category(faq.getCategory())
				.question(faq.getQuestion())
				.answer(faq.getAnswer())
				.build();
	}

	public List<FaqResponse> toFaqResponses(List<Faq> faqs) {
		return faqs.stream().map(this::toFaqResponse).toList();
	}

	public OrderResponse toOrderResponse(Order order) {
		List<OrderItemResponse> items = order.getItems().stream()
				.map(this::toOrderItemResponse)
				.toList();

		return OrderResponse.builder()
				.id(order.getId())
				.status(order.getStatus().name())
				.totalAmount(order.getTotalAmount())
				.trackingNumber(order.getTrackingNumber())
				.expectedDelivery(order.getExpectedDelivery())
				.createdAt(order.getCreatedAt())
				.items(items)
				.build();
	}

	public List<OrderResponse> toOrderResponses(List<Order> orders) {
		return orders.stream().map(this::toOrderResponse).toList();
	}

	private OrderItemResponse toOrderItemResponse(OrderItem item) {
		return OrderItemResponse.builder()
				.productId(item.getProduct().getId())
				.productName(item.getProduct().getName())
				.category(item.getProduct().getCategory())
				.quantity(item.getQuantity())
				.unitPrice(item.getUnitPrice())
				.build();
	}
}
