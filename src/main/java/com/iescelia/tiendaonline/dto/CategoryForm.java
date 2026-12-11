/*
    Archivo que lleva las validaciones Spring y MVC lo rellenan 
    con los datos del formulario mediante getters y setters

    DTO de entrada: recibe y valida lo que envía el formulario (nombre y descripción), 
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

public class CategoryForm {
    private Long id;

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String name;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    private String description;

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public void setDescription(String description) {
        this.description = (description == null || description.isBlank()) ? null : description.trim();
    }
}
