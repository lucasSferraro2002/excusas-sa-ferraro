package com.excusas.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "empleados")
public class EmpleadoEntity {
    @Id
    private int legajo;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String email;

    protected EmpleadoEntity() { }

    public EmpleadoEntity(int legajo, String nombre, String email) {
        this.legajo = legajo;
        this.nombre = nombre;
        this.email = email;
    }

    public int getLegajo() { return legajo; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
}
