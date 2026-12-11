package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.dto.CategoryForm;
import com.iescelia.tiendaonline.dto.CategoryResponse;
import com.iescelia.tiendaonline.entity.Category;
import com.iescelia.tiendaonline.exception.DuplicateResourceException;
import com.iescelia.tiendaonline.exception.ResourceInUseException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import com.iescelia.tiendaonline.mapper.CategoryMapper;
import com.iescelia.tiendaonline.repository.CategoryRepository;
import com.iescelia.tiendaonline.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor //Constructor con todos los campos final
@Transactional(readOnly = true) //Métodos publicos dentro de transacción de solo lectura
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public CategoryResponse findById(Long id) {
        return categoryMapper.toResponse(getCategoryOrThrow(id));
    }

    @Transactional
    public CategoryResponse save(CategoryForm form) {
        Category category = form.getId() == null
                ? prepareNewCategory(form)
                : prepareExistingCategory(form);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        Category category = getCategoryOrThrow(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new ResourceInUseException(
                    "No se puede eliminar la categoría '%s' porque tiene productos asociados"
                            .formatted(category.getName()));
        }
        categoryRepository.delete(category);
    }

    private Category prepareNewCategory(CategoryForm form) {
        if (categoryRepository.existsByNameIgnoreCase(form.getName())) {
            throw duplicateName(form.getName());
        }
        return categoryMapper.toEntity(form);
    }

    private Category prepareExistingCategory(CategoryForm form) {
        Category category = getCategoryOrThrow(form.getId());
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(form.getName(), form.getId())) {
            throw duplicateName(form.getName());
        }
        categoryMapper.updateEntity(category, form);
        return category;
    }

    private Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La categoría con id %d no existe".formatted(id)));
    }

    private DuplicateResourceException duplicateName(String name) {
        return new DuplicateResourceException(
                "Ya existe una categoría con el nombre '%s'".formatted(name));
    }
}