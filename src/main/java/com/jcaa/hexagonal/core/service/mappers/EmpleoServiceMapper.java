package com.jcaa.hexagonal.core.service.mappers;

import com.jcaa.hexagonal.core.domin.empleos.Empleo;
import com.jcaa.hexagonal.core.service.dto.EmpleoDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EmpleoServiceMapper {
    
    EmpleoServiceMapper INSTANCE = Mappers.getMapper(EmpleoServiceMapper.class);
    
    @Mapping(target = "id", expression = "java(domain.getId().getValue())")
    @Mapping(target = "nombre", expression = "java(domain.getNombre().getValue())")
    @Mapping(target = "categoria", expression = "java(domain.getCategoria().getValue())")
    @Mapping(target = "areaTrabajo", expression = "java(domain.getAreaTrabajo().getValue())")
    @Mapping(target = "empresa", expression = "java(domain.getEmpresa().getValue())")
    @Mapping(target = "nivel", expression = "java(domain.getNivel().getValue())")
    @Mapping(target = "sueldo", expression = "java(domain.getSueldo().getValue())")
    @Mapping(target = "funciones", expression = "java(domain.getFunciones().getValue())")
    @Mapping(target = "cargoJefe", expression = "java(domain.getCargoJefe().getValue())")
    EmpleoDto toDto(Empleo domain);
}

