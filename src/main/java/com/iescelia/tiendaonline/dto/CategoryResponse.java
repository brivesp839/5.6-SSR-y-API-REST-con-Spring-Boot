//DTO solo de lectura 

/*
    DTO de salida: lo que se entrega a la vista y a la API (id, nombre, descripción). 
    Es de solo lectura.
*/
package com.iescelia.tiendaonline.dto;

public record CategoryResponse(Long id, String name, String description) {
}
