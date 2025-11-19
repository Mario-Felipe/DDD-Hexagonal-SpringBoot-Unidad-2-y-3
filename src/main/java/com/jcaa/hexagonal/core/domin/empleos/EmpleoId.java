package com.jcaa.hexagonal.core.domin.empleos;

import com.jcaa.hexagonal.core.domin.ValueObject;

import java.util.List;
import java.util.UUID;

public class EmpleoId extends ValueObject {
    private final UUID value;
    
    public EmpleoId(UUID value) {
        if (value == null) {
            throw new IllegalArgumentException("El Id de empleo no puede ser nulo");
        }
        if (UUID.fromString("00000000-0000-0000-0000-000000000000").equals(value)) {
            throw new IllegalArgumentException("El Id de empleo no puede ser vacío");
        }
        this.value = value;
    }
    
    public static EmpleoId newId() {
        return new EmpleoId(UUID.randomUUID());
    }
    
    public UUID getValue() {
        return value;
    }
    
    @Override
    protected List<Object> getEqualityComponents() {
        return List.of(value);
    }
}

