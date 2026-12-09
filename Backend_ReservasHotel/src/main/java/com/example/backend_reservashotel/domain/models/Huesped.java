package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;

import java.time.LocalDateTime;

public class Huesped {
    private Long id;
    private String cedula;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;
    private LocalDateTime creado;
    private LocalDateTime modificado;

    // Constructor completo para reconstruir desde persistencia (Mapper -> toDomain)
    public Huesped(Long id, String cedula, String nombres, String apellidos,
                   String email, String telefono, LocalDateTime creado, LocalDateTime modificado) {
        this.id = id;
        this.cedula = cedula;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.creado = creado;
        this.modificado = modificado;
    }

    // Fábrica estática para creación desde petición de usuario
    public static Huesped nuevo(String cedula, String nombres, String apellidos, String email, String telefono) {
        // La cédula y el email son objetos de valor: se validan al crearse
        DocumentoIdentidad documento = new DocumentoIdentidad(cedula);
        Email correo = new Email(email);
        validarDatosBasicos(nombres, apellidos);
        return new Huesped(
                null,
                documento.valor(),
                nombres.trim(),
                apellidos.trim(),
                correo.valor(),
                normalizar(telefono),
                null,
                null
        );
    }

    // Mutación controlada para actualización de campos editables
    public void actualizar(String cedula, String nombres, String apellidos, String email, String telefono) {
        DocumentoIdentidad documento = new DocumentoIdentidad(cedula);
        Email correo = new Email(email);
        validarDatosBasicos(nombres, apellidos);
        this.cedula = documento.valor();
        this.nombres = nombres.trim();
        this.apellidos = apellidos.trim();
        this.email = correo.valor();
        this.telefono = normalizar(telefono);
    }

    private static void validarDatosBasicos(String nombres, String apellidos) {
        if (nombres == null || nombres.trim().isEmpty()) {
            throw new DatoInvalidoException("Los nombres no pueden estar vacíos");
        }
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new DatoInvalidoException("Los apellidos no pueden estar vacíos");
        }
    }

    private static String normalizar(String valor) {
        return (valor == null || valor.trim().isEmpty()) ? null : valor.trim();
    }

    public Long getId() {
        return id;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public LocalDateTime getCreado() {
        return creado;
    }

    public LocalDateTime getModificado() {
        return modificado;
    }
}