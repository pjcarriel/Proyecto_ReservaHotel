package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;
import com.example.backend_reservashotel.domain.exception.ReglaNegocioException;

import java.time.LocalDateTime;

// Representa el dominio del Usuario
public class Usuario {

    private Long id;
    private String username;
    private String password;
    private Rol rol;
    private boolean activo;
    private LocalDateTime creado;
    private LocalDateTime modificado;

    // Constructor
    public Usuario(Long id, String username, String password, Rol rol, boolean activo,
                   LocalDateTime creado, LocalDateTime modificado) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.activo = activo;
        this.creado = creado;
        this.modificado = modificado;
    }

    // Valores que son propios de un ingreso de usuario
    // Un usuario nuevo siempre inicia activo
    public static Usuario nuevo(String username, String password, Rol rol) {
        validarDatosBasicos(username, password, rol);
        return new Usuario(null, username.trim(), password, rol, true, null, null);
    }

    // Para actualizar, utilizar el objeto que ya fue convertido al dominio
    // SOLO CAMPOS QUE SON INGRESADOS POR EL USUARIO
    public void actualizar(String username, String password, Rol rol) {
        validarDatosBasicos(username, password, rol);
        this.username = username.trim();
        this.password = password;
        this.rol = rol;
    }

    // Activar o desactivar el acceso del usuario (no se puede repetir el mismo estado)
    public void cambiarEstado(boolean activo) {
        if (this.activo == activo) {
            throw new ReglaNegocioException(activo ? "El usuario ya está activo" : "El usuario ya está desactivado");
        }
        this.activo = activo;
    }

    // Reglas del dominio: username obligatorio y sin espacios, password obligatorio y rol obligatorio
    private static void validarDatosBasicos(String username, String password, Rol rol) {
        if (username == null || username.trim().isEmpty()) {
            throw new DatoInvalidoException("El username es obligatorio");
        }
        if (username.trim().contains(" ")) {
            throw new DatoInvalidoException("El username no puede tener espacios");
        }
        if (password == null || password.isBlank()) {
            throw new DatoInvalidoException("El password es obligatorio");
        }
        if (rol == null) {
            throw new DatoInvalidoException("El rol es obligatorio");
        }
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public LocalDateTime getCreado() {
        return creado;
    }

    public LocalDateTime getModificado() {
        return modificado;
    }
}
