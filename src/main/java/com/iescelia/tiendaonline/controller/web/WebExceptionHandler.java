//Manejador Global de errores

/*
    Atrapa lo que ningún controlador haya tratado, como app/Exceptions en Laravel. 
    Solo afecta a la web: la API tendrá el suyo, que responderá en JSON.
*/

package com.iescelia.tiendaonline.controller.web;

import com.iescelia.tiendaonline.exception.BusinessException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice(basePackages = "com.iescelia.tiendaonline.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleBusiness(BusinessException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/409";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDataIntegrity(Model model) {
        model.addAttribute("message", "No se pudo completar la operación porque los datos han cambiado. Inténtalo de nuevo.");
        return "error/409";
    }
}
