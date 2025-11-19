package com.jcaa.hexagonal.entrypoint.rest.v1;

import com.jcaa.hexagonal.core.service.EmpleoService;
import com.jcaa.hexagonal.core.service.dto.EmpleoDto;
import com.jcaa.hexagonal.entrypoint.rest.v1.dto.EmpleoRequest;
import com.jcaa.hexagonal.entrypoint.rest.v1.dto.EmpleoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/empleos")
@Tag(name = "Empleos", description = "Gestión de empleos")
@SecurityRequirement(name = "bearerAuth")
public class EmpleoController {
    
    private final EmpleoService empleoService;
    
    public EmpleoController(EmpleoService empleoService) {
        this.empleoService = empleoService;
    }
    
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar empleos", description = "Obtener todos los empleos")
    public ResponseEntity<List<EmpleoResponse>> getAllEmpleos() {
        List<EmpleoDto> empleos = empleoService.getAllEmpleos();
        List<EmpleoResponse> response = empleos.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener empleo por ID", description = "Obtener detalles de un empleo")
    public ResponseEntity<EmpleoResponse> getEmpleoById(@PathVariable UUID id) {
        EmpleoDto empleo = empleoService.getEmpleoById(id);
        return ResponseEntity.ok(toResponse(empleo));
    }
    
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Crear empleo", description = "Crear nuevo empleo")
    public ResponseEntity<EmpleoResponse> createEmpleo(@Valid @RequestBody EmpleoRequest request) {
        EmpleoDto empleo = empleoService.createEmpleo(
                request.getNombre(),
                request.getCategoria(),
                request.getAreaTrabajo(),
                request.getEmpresa(),
                request.getNivel(),
                request.getSueldo(),
                request.getFunciones(),
                request.getCargoJefe()
        );
        return new ResponseEntity<>(toResponse(empleo), HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Actualizar empleo", description = "Actualizar datos de un empleo")
    public ResponseEntity<EmpleoResponse> updateEmpleo(
            @PathVariable UUID id,
            @Valid @RequestBody EmpleoRequest request) {
        EmpleoDto empleo = empleoService.updateEmpleo(
                id,
                request.getNombre(),
                request.getCategoria(),
                request.getAreaTrabajo(),
                request.getEmpresa(),
                request.getNivel(),
                request.getSueldo(),
                request.getFunciones(),
                request.getCargoJefe()
        );
        return ResponseEntity.ok(toResponse(empleo));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Eliminar empleo", description = "Eliminar un empleo")
    public ResponseEntity<Void> deleteEmpleo(@PathVariable UUID id) {
        empleoService.deleteEmpleo(id);
        return ResponseEntity.noContent().build();
    }
    
    private EmpleoResponse toResponse(EmpleoDto dto) {
        return EmpleoResponse.builder()
                .id(dto.getId())
                .nombre(dto.getNombre())
                .categoria(dto.getCategoria())
                .areaTrabajo(dto.getAreaTrabajo())
                .empresa(dto.getEmpresa())
                .nivel(dto.getNivel())
                .sueldo(dto.getSueldo())
                .funciones(dto.getFunciones())
                .cargoJefe(dto.getCargoJefe())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .build();
    }
}

