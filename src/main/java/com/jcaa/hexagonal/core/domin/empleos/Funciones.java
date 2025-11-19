package com.jcaa.hexagonal.core.domin.empleos;

import com.jcaa.hexagonal.core.domin.ValueObject;

import java.util.List;
import java.util.Objects;

public class Funciones extends ValueObject {
    private final String value;
    
    public Funciones(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Las funciones no pueden estar vacías");
        }
        if (value.length() > 2000) {
            throw new IllegalArgumentException("Las funciones no pueden exceder 2000 caracteres");
        }
        this.value = value.trim();
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    protected List<Object> getEqualityComponents() {
        return List.of(value);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Funciones funciones = (Funciones) obj;
        return Objects.equals(value, funciones.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}

