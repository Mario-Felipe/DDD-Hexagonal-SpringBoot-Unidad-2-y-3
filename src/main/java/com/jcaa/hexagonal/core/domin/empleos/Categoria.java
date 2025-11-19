package com.jcaa.hexagonal.core.domin.empleos;

import com.jcaa.hexagonal.core.domin.ValueObject;

import java.util.List;
import java.util.Objects;

public class Categoria extends ValueObject {
    private final String value;
    
    public Categoria(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
        if (value.length() > 50) {
            throw new IllegalArgumentException("La categoría no puede exceder 50 caracteres");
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
        Categoria categoria = (Categoria) obj;
        return Objects.equals(value, categoria.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}

