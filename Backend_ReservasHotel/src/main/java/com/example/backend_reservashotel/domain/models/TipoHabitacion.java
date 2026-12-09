package com.example.backend_reservashotel.domain.models;

import com.example.backend_reservashotel.domain.exception.DatoInvalidoException;

import java.time.LocalDateTime;

public class TipoHabitacion {
    private static final int DESCRIPCION_MINIMA = 15;
    private static final int CAPACIDAD_MAXIMA = 10;

    private Long id;
    private String nombre;
    private String descripcion;
    private int capacidad;
    private LocalDateTime creado;
    private LocalDateTime modificado;

    public TipoHabitacion(Long id, String nombre, String descripcion, int capacidad,
                          LocalDateTime creado, LocalDateTime modificado) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.capacidad = capacidad;
        this.creado = creado;
        this.modificado = modificado;
    }

    // El id y las fechas de auditoria se asignan al persistir.
    public static TipoHabitacion nuevo(String nombre, String descripcion, int capacidad) {
        validarDatosBasicos(nombre, descripcion, capacidad);
        return new TipoHabitacion(null, nombre.trim(), descripcion.trim(), capacidad, null, null);
    }

    // Actualiza solo los campos ingresados por el usuario.
    public void actualizar(String nombre, String descripcion, int capacidad) {
        validarDatosBasicos(nombre, descripcion, capacidad);
        this.nombre = nombre.trim();
        this.descripcion = descripcion.trim();
        this.capacidad = capacidad;
    }

    // Reglas del dominio: nombre obligatorio, descripción de al menos 15 caracteres
    // y capacidad entre 1 y 10 personas
    private static void validarDatosBasicos(String nombre, String descripcion, int capacidad) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del tipo de habitación no puede estar vacío");
        }
        if (descripcion == null || descripcion.trim().length() < DESCRIPCION_MINIMA) {
            throw new DatoInvalidoException("La descripción debe tener al menos " + DESCRIPCION_MINIMA + " caracteres");
        }
        if (capacidad <= 0) {
            throw new DatoInvalidoException("La capacidad debe ser mayor a 0");
        }
        if (capacidad > CAPACIDAD_MAXIMA) {
            throw new DatoInvalidoException("La capacidad no puede superar " + CAPACIDAD_MAXIMA + " personas");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public LocalDateTime getCreado() {
        return creado;
    }

    public LocalDateTime getModificado() {
        return modificado;
    }
}
