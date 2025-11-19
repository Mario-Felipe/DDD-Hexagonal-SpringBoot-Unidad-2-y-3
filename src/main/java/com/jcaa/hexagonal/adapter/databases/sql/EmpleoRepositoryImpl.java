package com.jcaa.hexagonal.adapter.databases.sql;

import com.jcaa.hexagonal.adapter.databases.sql.mappers.EmpleoEntityMapper;
import com.jcaa.hexagonal.core.domin.empleos.Empleo;
import com.jcaa.hexagonal.core.domin.empleos.EmpleoId;
import com.jcaa.hexagonal.core.port.EmpleoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EmpleoRepositoryImpl implements EmpleoRepository {
    
    private final EmpleoJpaRepository jpaRepository;
    private final EmpleoEntityMapper mapper;
    
    public EmpleoRepositoryImpl(EmpleoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
        this.mapper = EmpleoEntityMapper.INSTANCE;
    }
    
    @Override
    public Empleo save(Empleo empleo) {
        EmpleoEntity entity;
        
        // Si existe, cargar y actualizar; si no, crear nuevo
        if (empleo.getId() != null && jpaRepository.existsById(empleo.getId().getValue())) {
            entity = jpaRepository.findById(empleo.getId().getValue())
                    .orElseThrow(() -> new RuntimeException("Empleo no encontrado"));
            // Preservar createdAt al actualizar
            java.time.LocalDateTime originalCreatedAt = entity.getCreatedAt();
            entity = mapper.toEntity(empleo);
            entity.setCreatedAt(originalCreatedAt);
        } else {
            entity = mapper.toEntity(empleo);
            if (entity.getCreatedAt() == null) {
                entity.setCreatedAt(java.time.LocalDateTime.now());
            }
        }
        
        EmpleoEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<Empleo> findById(EmpleoId id) {
        return jpaRepository.findById(id.getValue())
                .map(mapper::toDomain);
    }
    
    @Override
    public List<Empleo> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public void delete(EmpleoId id) {
        jpaRepository.deleteById(id.getValue());
    }
    
    @Override
    public boolean existsById(EmpleoId id) {
        return jpaRepository.existsById(id.getValue());
    }
}

