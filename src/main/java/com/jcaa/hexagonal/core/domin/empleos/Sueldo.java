package com.jcaa.hexagonal.core.domin.empleos;

import com.jcaa.hexagonal.core.domin.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class Sueldo extends ValueObject {
    private final BigDecimal value;
    
    public Sueldo(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("El sueldo no puede ser nulo");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El sueldo no puede ser negativo");
        }
        this.value = value.setScale(2, RoundingMode.HALF_UP);
    }
    
    public Sueldo(double value) {
        this(BigDecimal.valueOf(value));
    }
    
    public BigDecimal getValue() {
        return value;
    }
    
    @Override
    protected List<Object> getEqualityComponents() {
        return List.of(value);
    }
}

