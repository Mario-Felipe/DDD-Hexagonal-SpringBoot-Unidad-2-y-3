package com.jcaa.hexagonal.adapter.databases.sql.mappers;

import com.jcaa.hexagonal.adapter.databases.sql.UsuarioEntity;
import com.jcaa.hexagonal.core.domin.users.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UsuarioEntityMapper {
    
    UsuarioEntityMapper INSTANCE = Mappers.getMapper(UsuarioEntityMapper.class);
    
    default UsuarioEntity toEntity(Usuario domain) {
        if (domain == null) {
            return null;
        }
        
        return UsuarioEntity.builder()
                .id(domain.getId().getValue())
                .username(domain.getUserName().getValue())
                .email(domain.getEmail().getValue())
                .passwordHash(domain.getPasswordHash().getValue())
                .role(domain.getRole().getValue())
                .isActive(domain.isActive())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
    
    default Usuario toDomain(UsuarioEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Usuario.reconstitute(
                new UserId(entity.getId()),
                new UserName(entity.getUsername()),
                new Email(entity.getEmail()),
                new PasswordHash(entity.getPasswordHash()),
                new Role(entity.getRole()),
                entity.getIsActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
    
    default void updateEntity(Usuario domain, UsuarioEntity entity) {
        if (domain == null || entity == null) {
            return;
        }
        
        entity.setUsername(domain.getUserName().getValue());
        entity.setEmail(domain.getEmail().getValue());
        entity.setPasswordHash(domain.getPasswordHash().getValue());
        entity.setRole(domain.getRole().getValue());
        entity.setIsActive(domain.isActive());
        entity.setUpdatedAt(domain.getUpdatedAt());
    }
}

