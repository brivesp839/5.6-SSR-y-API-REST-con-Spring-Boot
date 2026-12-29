/*
    DTO de salida: lo que se entrega a la vista y a la API. 
    Es de solo lectura.
*/

package com.iescelia.tiendaonline.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
