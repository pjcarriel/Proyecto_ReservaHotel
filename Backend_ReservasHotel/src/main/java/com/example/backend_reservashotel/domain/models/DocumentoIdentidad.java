package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;

// Objeto de valor: documento del huésped (cédula ecuatoriana o pasaporte).
// Se valida al crearse; si existe, es válido.
public record DocumentoIdentidad(String valor) {

    public DocumentoIdentidad {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("La cédula no puede estar vacía");
        }
        valor = valor.trim().toUpperCase();
        if (valor.matches("\\d{10}")) {
            // Regla: la cédula ecuatoriana debe ser válida según su dígito verificador
            if (!esCedulaEcuatoriana(valor)) {
                throw new DatoInvalidoException("La cédula ecuatoriana no es válida");
            }
        } else if (!valor.matches("[A-Z0-9]{5,13}")) {
            // Regla: el pasaporte tiene entre 5 y 13 letras o números
            throw new DatoInvalidoException("El pasaporte debe tener entre 5 y 13 letras o números");
        }
    }

    // 10 dígitos, provincia 01-24 (o 30), tercer dígito menor a 6
    // y dígito verificador por módulo 10 (igual que en el frontend)
    private static boolean esCedulaEcuatoriana(String cedula) {
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30)) {
            return false;
        }
        if (cedula.charAt(2) - '0' >= 6) {
            return false;
        }
        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int producto = (cedula.charAt(i) - '0') * coeficientes[i];
            suma += producto > 9 ? producto - 9 : producto;
        }
        int verificador = (10 - suma % 10) % 10;
        return verificador == cedula.charAt(9) - '0';
    }
}
