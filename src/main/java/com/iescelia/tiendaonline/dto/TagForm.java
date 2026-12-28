/*
    DTO de entrada: recibe y valida lo que envía el formulario, 
    y limpia espacios.
*/

package com.iescelia.tiendaonline.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TagForm {

    private Long id;

    @NotBlank(message = "El nombre de la etiqueta es obligatorio")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    private String name;

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }
}
