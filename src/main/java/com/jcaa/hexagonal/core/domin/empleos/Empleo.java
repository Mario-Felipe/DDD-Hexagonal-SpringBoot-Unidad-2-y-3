package com.jcaa.hexagonal.core.domin.empleos;

import com.jcaa.hexagonal.core.domin.AggregateRoot;

import java.time.LocalDateTime;
import java.util.Objects;

public class Empleo extends AggregateRoot {
    private EmpleoId id;
    private Nombre nombre;
    private Categoria categoria;
    private AreaTrabajo areaTrabajo;
    private Empresa empresa;
    private Nivel nivel;
    private Sueldo sueldo;
    private Funciones funciones;
    private CargoJefe cargoJefe;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructor privado para JPA
    private Empleo() {
    }
    
    public Empleo(
            EmpleoId id,
            Nombre nombre,
            Categoria categoria,
            AreaTrabajo areaTrabajo,
            Empresa empresa,
            Nivel nivel,
            Sueldo sueldo,
            Funciones funciones,
            CargoJefe cargoJefe) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.areaTrabajo = areaTrabajo;
        this.empresa = empresa;
        this.nivel = nivel;
        this.sueldo = sueldo;
        this.funciones = funciones;
        this.cargoJefe = cargoJefe;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = null;
    }
    
    public static Empleo create(
            Nombre nombre,
            Categoria categoria,
            AreaTrabajo areaTrabajo,
            Empresa empresa,
            Nivel nivel,
            Sueldo sueldo,
            Funciones funciones,
            CargoJefe cargoJefe) {
        return new Empleo(
                EmpleoId.newId(),
                nombre,
                categoria,
                areaTrabajo,
                empresa,
                nivel,
                sueldo,
                funciones,
                cargoJefe
        );
    }
    
    // Método público para reconstrucción desde BD
    public static Empleo reconstitute(
            EmpleoId id,
            Nombre nombre,
            Categoria categoria,
            AreaTrabajo areaTrabajo,
            Empresa empresa,
            Nivel nivel,
            Sueldo sueldo,
            Funciones funciones,
            CargoJefe cargoJefe,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        Empleo empleo = new Empleo();
        empleo.id = id;
        empleo.nombre = nombre;
        empleo.categoria = categoria;
        empleo.areaTrabajo = areaTrabajo;
        empleo.empresa = empresa;
        empleo.nivel = nivel;
        empleo.sueldo = sueldo;
        empleo.funciones = funciones;
        empleo.cargoJefe = cargoJefe;
        empleo.createdAt = createdAt;
        empleo.updatedAt = updatedAt;
        return empleo;
    }
    
    public void update(
            Nombre nombre,
            Categoria categoria,
            AreaTrabajo areaTrabajo,
            Empresa empresa,
            Nivel nivel,
            Sueldo sueldo,
            Funciones funciones,
            CargoJefe cargoJefe) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.areaTrabajo = areaTrabajo;
        this.empresa = empresa;
        this.nivel = nivel;
        this.sueldo = sueldo;
        this.funciones = funciones;
        this.cargoJefe = cargoJefe;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters
    public EmpleoId getId() {
        return id;
    }
    
    public Nombre getNombre() {
        return nombre;
    }
    
    public Categoria getCategoria() {
        return categoria;
    }
    
    public AreaTrabajo getAreaTrabajo() {
        return areaTrabajo;
    }
    
    public Empresa getEmpresa() {
        return empresa;
    }
    
    public Nivel getNivel() {
        return nivel;
    }
    
    public Sueldo getSueldo() {
        return sueldo;
    }
    
    public Funciones getFunciones() {
        return funciones;
    }
    
    public CargoJefe getCargoJefe() {
        return cargoJefe;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Empleo empleo = (Empleo) obj;
        return Objects.equals(id, empleo.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

