/*
Errores de negocio con mensaje apto para el usuario (no encontrado, duplicado, en uso).
*/
package com.iescelia.tiendaonline.exception;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
