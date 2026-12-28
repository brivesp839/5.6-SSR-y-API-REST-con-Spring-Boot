package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.dto.BrandForm;
import com.iescelia.tiendaonline.dto.BrandResponse;
import com.iescelia.tiendaonline.entity.Brand;
import com.iescelia.tiendaonline.exception.DuplicateResourceException;
import com.iescelia.tiendaonline.exception.ResourceInUseException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import com.iescelia.tiendaonline.mapper.BrandMapper;
import com.iescelia.tiendaonline.repository.BrandRepository;
import com.iescelia.tiendaonline.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final BrandMapper brandMapper;

    public List<BrandResponse> findAll() {
        return brandRepository.findAll(Sort.by("name")).stream()
                .map(brandMapper::toResponse)
                .toList();
    }

    public BrandResponse findById(Long id) {
        return brandMapper.toResponse(getBrandOrThrow(id));
    }

    @Transactional
    public BrandResponse save(BrandForm form) {
        Brand brand = form.getId() == null
                ? prepareNewBrand(form)
                : prepareExistingBrand(form);
        return brandMapper.toResponse(brandRepository.save(brand));
    }

    @Transactional
    public void delete(Long id) {
        Brand brand = getBrandOrThrow(id);
        if (productRepository.existsByBrandId(id)) {
            throw new ResourceInUseException(
                    "No se puede eliminar la marca '%s' porque tiene productos asociados"
                            .formatted(brand.getName()));
        }
        brandRepository.delete(brand);
    }

    private Brand prepareNewBrand(BrandForm form) {
        if (brandRepository.existsByNameIgnoreCase(form.getName())) {
            throw duplicateName(form.getName());
        }
        return brandMapper.toEntity(form);
    }

    private Brand prepareExistingBrand(BrandForm form) {
        Brand brand = getBrandOrThrow(form.getId());
        if (brandRepository.existsByNameIgnoreCaseAndIdNot(form.getName(), form.getId())) {
            throw duplicateName(form.getName());
        }
        brandMapper.updateEntity(brand, form);
        return brand;
    }

    private Brand getBrandOrThrow(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La marca con id %d no existe".formatted(id)));
    }

    private DuplicateResourceException duplicateName(String name) {
        return new DuplicateResourceException(
                "Ya existe una marca con el nombre '%s'".formatted(name));
    }
}