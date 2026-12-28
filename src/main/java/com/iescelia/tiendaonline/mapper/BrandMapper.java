/*
    Traductor entre entidad y DTO: convierte Brand en BrandResponse 
    y aplica un BrandForm sobre una Brand.
*/

package com.iescelia.tiendaonline.mapper;

import com.iescelia.tiendaonline.dto.BrandForm;
import com.iescelia.tiendaonline.dto.BrandResponse;
import com.iescelia.tiendaonline.entity.Brand;
import org.springframework.stereotype.Component;

@Component
public class BrandMapper {

    public BrandResponse toResponse(Brand brand) {
        return new BrandResponse(
                brand.getId(),
                brand.getName(),
                brand.getCountry()
        );
    }

    public Brand toEntity(BrandForm form) {
        Brand brand = new Brand();
        updateEntity(brand, form);
        return brand;
    }

    public void updateEntity(Brand brand, BrandForm form) {
        brand.setName(form.getName());
        brand.setCountry(form.getCountry());
    }
}
