package com.jcaa.hexagonal.adapter.databases.sql;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "empleos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpleoEntity {
    
    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;
    
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;
    
    @Column(name = "categoria", nullable = false, length = 50)
    private String categoria;
    
    @Column(name = "area_trabajo", nullable = false, length = 100)
    private String areaTrabajo;
    
    @Column(name = "empresa", nullable = false, length = 100)
    private String empresa;
    
    @Column(name = "nivel", nullable = false, length = 50)
    private String nivel;
    
    @Column(name = "sueldo", nullable = false, precision = 18, scale = 2)
    private BigDecimal sueldo;
    
    @Column(name = "funciones", nullable = false, length = 2000)
    private String funciones;
    
    @Column(name = "cargo_jefe", nullable = false, length = 100)
    private String cargoJefe;
    
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime updatedAt;
}

