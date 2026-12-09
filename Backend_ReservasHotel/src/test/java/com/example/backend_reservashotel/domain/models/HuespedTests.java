package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HuespedTests {

    @Test
    void reglaCedulaEcuatorianaValida() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> Huesped.nuevo("1712345678", "Ana", "Pérez", "ana@mail.com", null));
        assertEquals("La cédula ecuatoriana no es válida", ex.getMessage());
        assertEquals("1710034065", Huesped.nuevo(" 1710034065 ", "Ana", "Pérez", "ana@mail.com", null).getCedula());
    }

    @Test
    void reglaPasaporteDe5A13Caracteres() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> Huesped.nuevo("AB12", "John", "Smith", "john@mail.com", null));
        assertEquals("El pasaporte debe tener entre 5 y 13 letras o números", ex.getMessage());
        assertThrows(DatoInvalidoException.class,
                () -> Huesped.nuevo("AB-123456", "John", "Smith", "john@mail.com", null));
        assertEquals("AB123456", Huesped.nuevo("ab123456", "John", "Smith", "john@mail.com", null).getCedula());
    }

    @Test
    void reglaEmailConFormatoValido() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> Huesped.nuevo("1710034065", "Ana", "Pérez", "ana@mail", null));
        assertEquals("El email no tiene un formato válido", ex.getMessage());
        assertEquals("ana@mail.com", Huesped.nuevo("1710034065", "Ana", "Pérez", " ana@mail.com ", null).getEmail());
    }
}
