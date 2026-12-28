package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.dto.TagForm;
import com.iescelia.tiendaonline.dto.TagResponse;
import com.iescelia.tiendaonline.entity.Tag;
import com.iescelia.tiendaonline.exception.DuplicateResourceException;
import com.iescelia.tiendaonline.exception.ResourceInUseException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import com.iescelia.tiendaonline.mapper.TagMapper;
import com.iescelia.tiendaonline.repository.ProductRepository;
import com.iescelia.tiendaonline.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagService {

    private final TagRepository tagRepository;
    private final ProductRepository productRepository;
    private final TagMapper tagMapper;

    public List<TagResponse> findAll() {
        return tagRepository.findAll(Sort.by("name")).stream()
                .map(tagMapper::toResponse)
                .toList();
    }

    public TagResponse findById(Long id) {
        return tagMapper.toResponse(getTagOrThrow(id));
    }

    @Transactional
    public TagResponse save(TagForm form) {
        Tag tag = form.getId() == null
                ? prepareNewTag(form)
                : prepareExistingTag(form);
        return tagMapper.toResponse(tagRepository.save(tag));
    }

    @Transactional
    public void delete(Long id) {
        Tag tag = getTagOrThrow(id);
        if (productRepository.existsByTagsId(id)) {
            throw new ResourceInUseException(
                    "No se puede eliminar la etiqueta '%s' porque tiene productos asociados"
                            .formatted(tag.getName()));
        }
        tagRepository.delete(tag);
    }

    private Tag prepareNewTag(TagForm form) {
        if (tagRepository.existsByNameIgnoreCase(form.getName())) {
            throw duplicateName(form.getName());
        }
        return tagMapper.toEntity(form);
    }

    private Tag prepareExistingTag(TagForm form) {
        Tag tag = getTagOrThrow(form.getId());
        if (tagRepository.existsByNameIgnoreCaseAndIdNot(form.getName(), form.getId())) {
            throw duplicateName(form.getName());
        }
        tagMapper.updateEntity(tag, form);
        return tag;
    }

    private Tag getTagOrThrow(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La etiqueta con id %d no existe".formatted(id)));
    }

    private DuplicateResourceException duplicateName(String name) {
        return new DuplicateResourceException(
                "Ya existe una etiqueta con el nombre '%s'".formatted(name));
    }
}
