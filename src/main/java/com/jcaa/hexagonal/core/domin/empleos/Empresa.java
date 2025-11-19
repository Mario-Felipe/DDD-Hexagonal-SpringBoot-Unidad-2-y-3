package com.jcaa.hexagonal.core.domin.empleos;

import com.jcaa.hexagonal.core.domin.ValueObject;

import java.util.List;
import java.util.Objects;

public class Empresa extends ValueObject {
    private final String value;
    
    public Empresa(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("La empresa no puede estar vacía");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("La empresa no puede exceder 100 caracteres");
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
        Empresa empresa = (Empresa) obj;
        return Objects.equals(value, empresa.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}

