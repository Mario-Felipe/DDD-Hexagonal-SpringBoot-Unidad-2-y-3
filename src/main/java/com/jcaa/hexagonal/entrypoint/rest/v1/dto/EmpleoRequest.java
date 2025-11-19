package com.jcaa.hexagonal.entrypoint.rest.v1.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EmpleoRequest {
    @NotBlank(message = "El nombre es requerido")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;
    
    @NotBlank(message = "La categoría es requerida")
    @Size(max = 50, message = "La categoría no puede exceder 50 caracteres")
    private String categoria;
    
    @NotBlank(message = "El área de trabajo es requerida")
    @Size(max = 100, message = "El área de trabajo no puede exceder 100 caracteres")
    private String areaTrabajo;
    
    @NotBlank(message = "La empresa es requerida")
    @Size(max = 100, message = "La empresa no puede exceder 100 caracteres")
    private String empresa;
    
    @NotBlank(message = "El nivel es requerido")
    @Size(max = 50, message = "El nivel no puede exceder 50 caracteres")
    private String nivel;
    
    @NotNull(message = "El sueldo es requerido")
    @DecimalMin(value = "0.0", inclusive = false, message = "El sueldo debe ser mayor que 0")
    private BigDecimal sueldo;
    
    @NotBlank(message = "Las funciones son requeridas")
    @Size(max = 2000, message = "Las funciones no pueden exceder 2000 caracteres")
    private String funciones;
    
    @NotBlank(message = "El cargo del jefe es requerido")
    @Size(max = 100, message = "El cargo del jefe no puede exceder 100 caracteres")
    private String cargoJefe;
}

