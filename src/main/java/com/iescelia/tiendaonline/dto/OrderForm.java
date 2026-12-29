/*
    DTO de entrada: recibe y valida lo que envía el formulario, 
    y limpia espacios.
*/

package com.iescelia.tiendaonline.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OrderForm {

    @Valid
    @NotEmpty(message = "El pedido debe tener al menos un producto")
    private List<OrderItemForm> items = new ArrayList<>();
}
