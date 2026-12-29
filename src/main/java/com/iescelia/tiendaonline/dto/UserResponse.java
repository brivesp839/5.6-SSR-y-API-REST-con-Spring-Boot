/*
    DTO de salida: lo que se entrega a la vista y a la API. 
    Es de solo lectura.
*/

package com.iescelia.tiendaonline.dto;

import com.iescelia.tiendaonline.enums.RoleName;

import java.util.List;

public record UserResponse(
        Long id,
        String username,
        String email,
        boolean enabled,
        List<RoleName> roles
) {
}
