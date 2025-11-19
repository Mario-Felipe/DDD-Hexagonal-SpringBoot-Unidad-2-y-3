package com.jcaa.hexagonal.core.service;

import com.jcaa.hexagonal.core.domin.empleos.*;
import com.jcaa.hexagonal.core.domin.exception.NotFoundException;
import com.jcaa.hexagonal.core.port.EmpleoRepository;
import com.jcaa.hexagonal.core.service.dto.EmpleoDto;
import com.jcaa.hexagonal.core.service.mappers.EmpleoServiceMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmpleoService {
    
    private final EmpleoRepository empleoRepository;
    
    public EmpleoService(EmpleoRepository empleoRepository) {
        this.empleoRepository = empleoRepository;
    }
    
    public EmpleoDto createEmpleo(
            String nombre,
            String categoria,
            String areaTrabajo,
            String empresa,
            String nivel,
            BigDecimal sueldo,
            String funciones,
            String cargoJefe) {
        
        Empleo empleo = Empleo.create(
                new Nombre(nombre),
                new Categoria(categoria),
                new AreaTrabajo(areaTrabajo),
                new Empresa(empresa),
                new Nivel(nivel),
                new Sueldo(sueldo),
                new Funciones(funciones),
                new CargoJefe(cargoJefe)
        );
        
        empleo = empleoRepository.save(empleo);
        return EmpleoServiceMapper.INSTANCE.toDto(empleo);
    }
    
    @Transactional(readOnly = true)
    public EmpleoDto getEmpleoById(UUID id) {
        Empleo empleo = empleoRepository.findById(new EmpleoId(id))
                .orElseThrow(() -> new NotFoundException("Empleo", id));
        return EmpleoServiceMapper.INSTANCE.toDto(empleo);
    }
    
    @Transactional(readOnly = true)
    public List<EmpleoDto> getAllEmpleos() {
        return empleoRepository.findAll().stream()
                .map(EmpleoServiceMapper.INSTANCE::toDto)
                .collect(Collectors.toList());
    }
    
    public EmpleoDto updateEmpleo(
            UUID id,
            String nombre,
            String categoria,
            String areaTrabajo,
            String empresa,
            String nivel,
            BigDecimal sueldo,
            String funciones,
            String cargoJefe) {
        
        Empleo empleo = empleoRepository.findById(new EmpleoId(id))
                .orElseThrow(() -> new NotFoundException("Empleo", id));
        
        empleo.update(
                new Nombre(nombre),
                new Categoria(categoria),
                new AreaTrabajo(areaTrabajo),
                new Empresa(empresa),
                new Nivel(nivel),
                new Sueldo(sueldo),
                new Funciones(funciones),
                new CargoJefe(cargoJefe)
        );
        
        empleo = empleoRepository.save(empleo);
        return EmpleoServiceMapper.INSTANCE.toDto(empleo);
    }
    
    public void deleteEmpleo(UUID id) {
        Empleo empleo = empleoRepository.findById(new EmpleoId(id))
                .orElseThrow(() -> new NotFoundException("Empleo", id));
        empleoRepository.delete(empleo.getId());
    }
}

