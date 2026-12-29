//Listado

package com.iescelia.tiendaonline.dto;

import com.iescelia.tiendaonline.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryResponse(
        Long id,
        Instant createdAt,
        OrderStatus status,
        String username,
        BigDecimal total
) {
}