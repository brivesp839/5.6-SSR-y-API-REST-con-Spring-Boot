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
public class BrandForm {

    private Long id;

    @NotBlank(message = "El nombre de la marca es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String name;

    @NotBlank(message = "El país de la marca es obligatorio")
    @Size(max = 100, message = "El país no puede superar los 100 caracteres")
    private String country;

    //Limipia espacios
    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public void setCountry(String country) {
        this.country = country == null ? null : country.trim();
    }
}
