// Excepción para acciones no permitidas, ej: desactivar al último administrador
package com.iescelia.tiendaonline.exception;

public class InvalidOperationException extends BusinessException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
