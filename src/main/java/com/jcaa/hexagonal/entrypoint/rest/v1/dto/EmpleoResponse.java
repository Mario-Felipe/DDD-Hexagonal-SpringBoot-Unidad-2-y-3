package com.jcaa.hexagonal.entrypoint.rest.v1.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpleoResponse {
    private UUID id;
    private String nombre;
    private String categoria;
    private String areaTrabajo;
    private String empresa;
    private String nivel;
    private BigDecimal sueldo;
    private String funciones;
    private String cargoJefe;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

