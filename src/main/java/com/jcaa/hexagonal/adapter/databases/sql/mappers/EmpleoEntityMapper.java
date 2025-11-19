package com.jcaa.hexagonal.adapter.databases.sql.mappers;

import com.jcaa.hexagonal.adapter.databases.sql.EmpleoEntity;
import com.jcaa.hexagonal.core.domin.empleos.*;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EmpleoEntityMapper {
    
    EmpleoEntityMapper INSTANCE = Mappers.getMapper(EmpleoEntityMapper.class);
    
    default EmpleoEntity toEntity(Empleo domain) {
        if (domain == null) {
            return null;
        }
        
        return EmpleoEntity.builder()
                .id(domain.getId().getValue())
                .nombre(domain.getNombre().getValue())
                .categoria(domain.getCategoria().getValue())
                .areaTrabajo(domain.getAreaTrabajo().getValue())
                .empresa(domain.getEmpresa().getValue())
                .nivel(domain.getNivel().getValue())
                .sueldo(domain.getSueldo().getValue())
                .funciones(domain.getFunciones().getValue())
                .cargoJefe(domain.getCargoJefe().getValue())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
    
    default Empleo toDomain(EmpleoEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Empleo.reconstitute(
                new EmpleoId(entity.getId()),
                new Nombre(entity.getNombre()),
                new Categoria(entity.getCategoria()),
                new AreaTrabajo(entity.getAreaTrabajo()),
                new Empresa(entity.getEmpresa()),
                new Nivel(entity.getNivel()),
                new Sueldo(entity.getSueldo()),
                new Funciones(entity.getFunciones()),
                new CargoJefe(entity.getCargoJefe()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}

