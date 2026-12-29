//Detalle

package com.iescelia.tiendaonline.dto;

import com.iescelia.tiendaonline.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Instant createdAt,
        OrderStatus status,
        String username,
        List<OrderItemResponse> items,
        BigDecimal total
) {
}