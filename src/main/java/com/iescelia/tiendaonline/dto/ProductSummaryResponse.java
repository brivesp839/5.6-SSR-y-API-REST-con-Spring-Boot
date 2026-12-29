/*
    DTO de salida: lo que se entrega a la vista y a la API. 
    Es de solo lectura.
*/

package com.iescelia.tiendaonline.dto;

import java.math.BigDecimal;

public record ProductSummaryResponse(
        Long id,
        String name,
        BigDecimal price,
        Integer stock,
        String categoryName,
        String brandName) {
}
