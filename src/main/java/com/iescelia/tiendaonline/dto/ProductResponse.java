package com.iescelia.tiendaonline.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        CategoryResponse category,
        BrandResponse brand,
        List<TagResponse> tags
) {
}


