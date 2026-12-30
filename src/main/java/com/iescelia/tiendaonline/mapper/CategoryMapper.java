//clase sin estado que se inyectará en el servicio. Lo mantenemos manual y explícito.

/*
    Traductor entre entidad y DTO: convierte Category en CategoryResponse 
    y aplica un CategoryForm sobre una Category.
*/
package com.iescelia.tiendaonline.mapper;

import com.iescelia.tiendaonline.dto.CategoryForm;
import com.iescelia.tiendaonline.dto.CategoryResponse;
import com.iescelia.tiendaonline.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription());
    }

    public Category toEntity(CategoryForm form) {
        Category category = new Category();
        updateEntity(category, form);
        return category;
    }

    public void updateEntity(Category category, CategoryForm form) {
        category.setName(form.getName());
        category.setDescription(form.getDescription());
    }

    //Rellena el formulario con los datos actuales
    public CategoryForm toForm(CategoryResponse category) {
        CategoryForm form = new CategoryForm();
        form.setId(category.id());
        form.setName(category.name());
        form.setDescription(category.description());
        return form;
    }
}