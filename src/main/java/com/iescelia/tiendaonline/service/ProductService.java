package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.dto.ProductForm;
import com.iescelia.tiendaonline.dto.ProductResponse;
import com.iescelia.tiendaonline.dto.ProductSummaryResponse;
import com.iescelia.tiendaonline.entity.Brand;
import com.iescelia.tiendaonline.entity.Category;
import com.iescelia.tiendaonline.entity.Product;
import com.iescelia.tiendaonline.entity.Tag;
import com.iescelia.tiendaonline.exception.ResourceInUseException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import com.iescelia.tiendaonline.mapper.ProductMapper;
import com.iescelia.tiendaonline.repository.BrandRepository;
import com.iescelia.tiendaonline.repository.CategoryRepository;
import com.iescelia.tiendaonline.repository.OrderItemRepository;
import com.iescelia.tiendaonline.repository.ProductRepository;
import com.iescelia.tiendaonline.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final TagRepository tagRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductMapper productMapper;

    public Page<ProductSummaryResponse> findAll(Pageable pageable) {
        return productRepository.findAll(pageable).map(productMapper::toSummary);
    }

    public Page<ProductSummaryResponse> findByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable).map(productMapper::toSummary);
    }

    public Page<ProductSummaryResponse> findByBrand(Long brandId, Pageable pageable) {
        return productRepository.findByBrandId(brandId, pageable).map(productMapper::toSummary);
    }

    public Page<ProductSummaryResponse> searchByName(String name, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(name, pageable).map(productMapper::toSummary);
    }

    public ProductResponse findById(Long id) {
        return productMapper.toResponse(getProductOrThrow(id));
    }

    @Transactional
    public ProductResponse save(ProductForm form) {
        Product product = form.getId() == null
                ? new Product()
                : getProductOrThrow(form.getId());
        Category category = getCategoryOrThrow(form.getCategoryId());
        Brand brand = getBrandOrThrow(form.getBrandId());
        Set<Tag> tags = getTagsOrThrow(form.getTagIds());

        productMapper.updateEntity(product, form, category, brand, tags);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = getProductOrThrow(id);
        if (orderItemRepository.existsByProductId(id)) {
            throw new ResourceInUseException(
                    "No se puede eliminar el producto '%s' porque aparece en pedidos realizados"
                            .formatted(product.getName()));
        }
        productRepository.delete(product);
    }

    private Product getProductOrThrow(Long id) {
        return productRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El producto con id %d no existe".formatted(id)));
    }

    private Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La categoría con id %d no existe".formatted(id)));
    }

    private Brand getBrandOrThrow(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La marca con id %d no existe".formatted(id)));
    }

    private Set<Tag> getTagsOrThrow(Set<Long> ids) {
        Set<Tag> tags = new HashSet<>(tagRepository.findAllById(ids));
        if (tags.size() != ids.size()) {
            throw new ResourceNotFoundException("Alguna de las etiquetas seleccionadas no existe");
        }
        return tags;
    }
}
