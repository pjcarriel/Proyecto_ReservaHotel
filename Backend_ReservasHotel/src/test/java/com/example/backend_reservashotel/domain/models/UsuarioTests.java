package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;
import com.example.backend_reservashotel.domain.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioTests {

    @Test
    void nuevoRecortaElUsernameEIniciaActivo() {
        Usuario usuario = Usuario.nuevo("  recepcion1 ", "clave12345", Rol.RECEPCIONISTA);

        assertEquals("recepcion1", usuario.getUsername());
        assertTrue(usuario.isActivo());
    }

    @Test
    void reglaUsernameObligatorio() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> Usuario.nuevo("  ", "clave12345", Rol.ADMIN));
        assertEquals("El username es obligatorio", ex.getMessage());
    }

    @Test
    void reglaUsernameSinEspacios() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> Usuario.nuevo("mi usuario", "clave12345", Rol.ADMIN));
        assertEquals("El username no puede tener espacios", ex.getMessage());
    }

    @Test
    void reglaPasswordObligatorio() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> Usuario.nuevo("admin", " ", Rol.ADMIN));
        assertEquals("El password es obligatorio", ex.getMessage());
    }

    @Test
    void reglaRolObligatorio() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> Usuario.nuevo("admin", "clave12345", null));
        assertEquals("El rol es obligatorio", ex.getMessage());
    }

    @Test
    void actualizarAplicaLasMismasReglas() {
        Usuario usuario = Usuario.nuevo("admin", "clave12345", Rol.ADMIN);

        assertThrows(DatoInvalidoException.class, () -> usuario.actualizar("admin", "clave12345", null));
        assertEquals(Rol.ADMIN, usuario.getRol());
    }

    @Test
    void reglaNoRepetirElMismoEstado() {
        Usuario usuario = Usuario.nuevo("admin", "clave12345", Rol.ADMIN);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> usuario.cambiarEstado(true));
        assertEquals("El usuario ya está activo", ex.getMessage());

        usuario.cambiarEstado(false);
        assertFalse(usuario.isActivo());
        assertThrows(ReglaNegocioException.class, () -> usuario.cambiarEstado(false));
    }
}
