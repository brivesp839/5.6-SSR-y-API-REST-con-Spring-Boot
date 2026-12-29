package com.iescelia.tiendaonline.mapper;

import com.iescelia.tiendaonline.dto.OrderItemResponse;
import com.iescelia.tiendaonline.dto.OrderResponse;
import com.iescelia.tiendaonline.dto.OrderSummaryResponse;
import com.iescelia.tiendaonline.entity.Order;
import com.iescelia.tiendaonline.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderSummaryResponse toSummary(Order order) {
        return new OrderSummaryResponse(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getUser().getUsername(),
                order.getTotal()
        );
    }

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toItemResponse)
                .sorted((a, b) -> a.productName().compareTo(b.productName()))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getUser().getUsername(),
                items,
                order.getTotal()
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}
