/* 
    Excepción de Stock. Dice que non queda suficiente stock sin indicar las 
    unidades exactas
*/
package com.iescelia.tiendaonline.exception;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
