/*
    Traductor entre entidad y DTO: convierte Tag en TagResponse 
    y aplica un TagForm sobre una Tag.
*/

package com.iescelia.tiendaonline.mapper;

import com.iescelia.tiendaonline.dto.TagForm;
import com.iescelia.tiendaonline.dto.TagResponse;
import com.iescelia.tiendaonline.entity.Tag;
import org.springframework.stereotype.Component;

@Component
public class TagMapper {

    public TagResponse toResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }

    public Tag toEntity(TagForm form) {
        Tag tag = new Tag();
        updateEntity(tag, form);
        return tag;
    }

    public void updateEntity(Tag tag, TagForm form) {
        tag.setName(form.getName());
    }

    //Rellena el formulario con los datos actuales
    public TagForm toForm(TagResponse tag) {
        TagForm form = new TagForm();
        form.setId(tag.id());
        form.setName(tag.name());
        return form;
    }
}
