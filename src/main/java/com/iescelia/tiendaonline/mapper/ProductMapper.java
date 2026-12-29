package com.iescelia.tiendaonline.mapper;

import com.iescelia.tiendaonline.dto.ProductForm;
import com.iescelia.tiendaonline.dto.ProductResponse;
import com.iescelia.tiendaonline.dto.ProductSummaryResponse;
import com.iescelia.tiendaonline.dto.TagResponse;
import com.iescelia.tiendaonline.entity.Brand;
import com.iescelia.tiendaonline.entity.Category;
import com.iescelia.tiendaonline.entity.Product;
import com.iescelia.tiendaonline.entity.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final TagMapper tagMapper;

    public ProductSummaryResponse toSummary(Product product) {
        return new ProductSummaryResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getName(),
                product.getBrand().getName()
        );
    }

    public ProductResponse toResponse(Product product) {
        List<TagResponse> tags = product.getTags().stream()
                .map(tagMapper::toResponse)
                .sorted((a, b) -> a.name().compareTo(b.name()))
                .toList();

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                categoryMapper.toResponse(product.getCategory()),
                brandMapper.toResponse(product.getBrand()),
                tags
        );
    }

    public void updateEntity(Product product, ProductForm form,
                             Category category, Brand brand, Set<Tag> tags) {
        product.setName(form.getName());
        product.setDescription(form.getDescription());
        product.setPrice(form.getPrice());
        product.setStock(form.getStock());
        product.setCategory(category);
        product.setBrand(brand);
        product.getTags().retainAll(tags);
        product.getTags().addAll(tags);
    }
}