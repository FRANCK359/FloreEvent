package com.location.event.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceInUseException.class)
    public String handleResourceInUse(ResourceInUseException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(DataIntegrityViolationException ex, Model model) {
        String message = ex.getMostSpecificCause().getMessage();
        if (message.contains("foreign key constraint")) {
            model.addAttribute("errorMessage", "Cette ressource est utilisée par d'autres enregistrements et ne peut pas être supprimée.");
        } else {
            model.addAttribute("errorMessage", "Erreur d'intégrité des données: " + message);
        }
        return "error";
    }
}