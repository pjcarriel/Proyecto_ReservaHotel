package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;

// Objeto de valor: email del huésped. Se valida al crearse.
public record Email(String valor) {

    private static final String FORMATO = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    public Email {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("El email es obligatorio");
        }
        valor = valor.trim();
        // Regla: el email debe tener un formato válido (usuario@dominio.ext)
        if (!valor.matches(FORMATO)) {
            throw new DatoInvalidoException("El email no tiene un formato válido");
        }
    }
}
