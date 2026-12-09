package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TipoHabitacionTests {

    @Test
    void reglaNombreObligatorio() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> TipoHabitacion.nuevo(" ", "Habitación para dos personas", 2));
        assertEquals("El nombre del tipo de habitación no puede estar vacío", ex.getMessage());
    }

    @Test
    void reglaDescripcionMinima() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> TipoHabitacion.nuevo("Doble", "Muy corta", 2));
        assertEquals("La descripción debe tener al menos 15 caracteres", ex.getMessage());
        assertThrows(DatoInvalidoException.class, () -> TipoHabitacion.nuevo("Doble", null, 2));
    }

    @Test
    void reglaCapacidadMayorACero() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> TipoHabitacion.nuevo("Doble", "Habitación para dos personas", 0));
        assertEquals("La capacidad debe ser mayor a 0", ex.getMessage());
    }

    @Test
    void reglaCapacidadMaxima() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> TipoHabitacion.nuevo("Suite", "Suite familiar con vista al mar", 11));
        assertEquals("La capacidad no puede superar 10 personas", ex.getMessage());
        assertEquals(10, TipoHabitacion.nuevo("Suite", "Suite familiar con vista al mar", 10).getCapacidad());
    }

    @Test
    void nuevoRecortaNombreYDescripcion() {
        TipoHabitacion tipo = TipoHabitacion.nuevo("  Doble ", "  Habitación para dos personas  ", 2);

        assertEquals("Doble", tipo.getNombre());
        assertEquals("Habitación para dos personas", tipo.getDescripcion());
    }
}
