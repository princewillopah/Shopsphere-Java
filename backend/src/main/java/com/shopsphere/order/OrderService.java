package com.shopsphere.order;

import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.order.dto.CreateOrderRequest;
import com.shopsphere.order.dto.OrderItemRequest;
import com.shopsphere.order.dto.OrderItemResponse;
import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    @Transactional
    public OrderResponse create(User user, CreateOrderRequest request) {
        Order order = Order.builder()
                .user(user)
                .shippingAddress(request.shippingAddress())
                .paymentMethod(request.paymentMethod())
                .status("Processing")
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest item : request.items()) {
            Product product = products.findById(parseId(item.product()))
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            BigDecimal price = item.price() != null ? item.price() : product.getPrice();
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(item.quantity())
                    .price(price)
                    .build();
            order.addItem(orderItem);
            total = total.add(price.multiply(BigDecimal.valueOf(item.quantity())));
        }
        // Server-computed total prevents client-side price tampering.
        order.setTotalAmount(total);

        return toResponse(orders.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> myOrders(UUID userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        ProductResponse.from(i.getProduct()), i.getQuantity(), i.getPrice()))
                .toList();
        return new OrderResponse(
                order.getId().toString(),
                order.getUser().getId().toString(),
                items,
                order.getTotalAmount(),
                order.getStatus(),
                order.getShippingAddress(),
                order.getPaymentMethod(),
                order.getCreatedAt()
        );
    }

    private UUID parseId(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException ex) {
            throw new ResourceNotFoundException("Product not found");
        }
    }
}
