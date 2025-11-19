package com.jcaa.hexagonal.core.service;

import com.jcaa.hexagonal.core.domin.empleos.AreaTrabajo;
import com.jcaa.hexagonal.core.domin.empleos.CargoJefe;
import com.jcaa.hexagonal.core.domin.empleos.Categoria;
import com.jcaa.hexagonal.core.domin.empleos.Empleo;
import com.jcaa.hexagonal.core.domin.empleos.EmpleoId;
import com.jcaa.hexagonal.core.domin.empleos.Empresa;
import com.jcaa.hexagonal.core.domin.empleos.Funciones;
import com.jcaa.hexagonal.core.domin.empleos.Nivel;
import com.jcaa.hexagonal.core.domin.empleos.Nombre;
import com.jcaa.hexagonal.core.domin.empleos.Sueldo;
import com.jcaa.hexagonal.core.domin.exception.NotFoundException;
import com.jcaa.hexagonal.core.port.EmpleoRepository;
import com.jcaa.hexagonal.core.service.dto.EmpleoDto;
import com.jcaa.hexagonal.core.service.mappers.EmpleoServiceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpleoServiceTest {

    private EmpleoRepository empleoRepository;
    private EmpleoService empleoService;

    @BeforeEach
    void setUp() {
        empleoRepository = mock(EmpleoRepository.class);
        empleoService = new EmpleoService(empleoRepository);
    }

    @Test
    void createEmpleoShouldPersistAndReturnDto() {
        BigDecimal sueldo = new BigDecimal("5000");

        Empleo empleo = Empleo.create(
                new Nombre("Desarrollador"),
                new Categoria("IT"),
                new AreaTrabajo("Desarrollo"),
                new Empresa("Empresa X"),
                new Nivel("Junior"),
                new Sueldo(sueldo),
                new Funciones("Desarrollar funcionalidades"),
                new CargoJefe("Lider de proyecto")
        );

        when(empleoRepository.save(any(Empleo.class))).thenReturn(empleo);

        EmpleoDto dto = empleoService.createEmpleo(
                "Desarrollador",
                "IT",
                "Desarrollo",
                "Empresa X",
                "Junior",
                sueldo,
                "Desarrollar funcionalidades",
                "Lider de proyecto"
        );

        assertNotNull(dto);
        assertEquals("Desarrollador", dto.getNombre());
        assertEquals("IT", dto.getCategoria());
        assertEquals("Empresa X", dto.getEmpresa());
    }

    @Test
    void getEmpleoByIdShouldReturnDtoWhenExists() {
        UUID id = UUID.randomUUID();
        Empleo empleo = Empleo.create(
                new Nombre("Desarrollador"),
                new Categoria("IT"),
                new AreaTrabajo("Desarrollo"),
                new Empresa("Empresa X"),
                new Nivel("Junior"),
                new Sueldo(new BigDecimal("5000")),
                new Funciones("Desarrollar funcionalidades"),
                new CargoJefe("Lider de proyecto")
        );

        when(empleoRepository.findById(new EmpleoId(id))).thenReturn(Optional.of(empleo));

        EmpleoDto dto = empleoService.getEmpleoById(id);

        assertNotNull(dto);
        assertEquals("Desarrollador", dto.getNombre());
    }

    @Test
    void getEmpleoByIdShouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();

        when(empleoRepository.findById(new EmpleoId(id))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> empleoService.getEmpleoById(id));
    }

    @Test
    void getAllEmpleosShouldMapAllToDtos() {
        Empleo empleo1 = Empleo.create(
                new Nombre("Desarrollador"),
                new Categoria("IT"),
                new AreaTrabajo("Desarrollo"),
                new Empresa("Empresa X"),
                new Nivel("Junior"),
                new Sueldo(new BigDecimal("5000")),
                new Funciones("Desarrollar funcionalidades"),
                new CargoJefe("Lider de proyecto")
        );

        Empleo empleo2 = Empleo.create(
                new Nombre("Analista"),
                new Categoria("IT"),
                new AreaTrabajo("Análisis"),
                new Empresa("Empresa Y"),
                new Nivel("Senior"),
                new Sueldo(new BigDecimal("8000")),
                new Funciones("Analizar requerimientos"),
                new CargoJefe("Gerente de TI")
        );

        when(empleoRepository.findAll()).thenReturn(List.of(empleo1, empleo2));

        List<EmpleoDto> empleos = empleoService.getAllEmpleos();

        assertEquals(2, empleos.size());
        assertEquals("Desarrollador", empleos.get(0).getNombre());
        assertEquals("Analista", empleos.get(1).getNombre());
    }

    @Test
    void updateEmpleoShouldPersistChanges() {
        UUID id = UUID.randomUUID();
        Empleo empleo = Empleo.create(
                new Nombre("Desarrollador"),
                new Categoria("IT"),
                new AreaTrabajo("Desarrollo"),
                new Empresa("Empresa X"),
                new Nivel("Junior"),
                new Sueldo(new BigDecimal("5000")),
                new Funciones("Desarrollar funcionalidades"),
                new CargoJefe("Lider de proyecto")
        );

        when(empleoRepository.findById(new EmpleoId(id))).thenReturn(Optional.of(empleo));
        when(empleoRepository.save(any(Empleo.class))).thenReturn(empleo);

        EmpleoDto dto = empleoService.updateEmpleo(
                id,
                "Arquitecto",
                "IT",
                "Arquitectura",
                "Empresa Z",
                "Senior",
                new BigDecimal("9000"),
                "Diseñar arquitectura",
                "CTO"
        );

        assertNotNull(dto);
        assertEquals("Arquitecto", dto.getNombre());
        assertEquals("Empresa Z", dto.getEmpresa());
    }

    @Test
    void updateEmpleoShouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();

        when(empleoRepository.findById(new EmpleoId(id))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> empleoService.updateEmpleo(
                id,
                "Arquitecto",
                "IT",
                "Arquitectura",
                "Empresa Z",
                "Senior",
                new BigDecimal("9000"),
                "Diseñar arquitectura",
                "CTO"
        ));
    }

    @Test
    void deleteEmpleoShouldInvokeRepositoryDelete() {
        UUID id = UUID.randomUUID();
        Empleo empleo = Empleo.create(
                new Nombre("Desarrollador"),
                new Categoria("IT"),
                new AreaTrabajo("Desarrollo"),
                new Empresa("Empresa X"),
                new Nivel("Junior"),
                new Sueldo(new BigDecimal("5000")),
                new Funciones("Desarrollar funcionalidades"),
                new CargoJefe("Lider de proyecto")
        );

        when(empleoRepository.findById(new EmpleoId(id))).thenReturn(Optional.of(empleo));

        empleoService.deleteEmpleo(id);

        verify(empleoRepository).delete(empleo.getId());
    }

    @Test
    void deleteEmpleoShouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();

        when(empleoRepository.findById(new EmpleoId(id))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> empleoService.deleteEmpleo(id));
    }
}

