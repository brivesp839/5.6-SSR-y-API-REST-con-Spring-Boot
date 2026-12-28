/*
    DTO de salida: lo que se entrega a la vista y a la API. 
    Es de solo lectura.
*/

package com.iescelia.tiendaonline.dto;

public record BrandResponse(Long id, String name, String country) {
}