package com.jcaa.hexagonal.core.port;

import com.jcaa.hexagonal.core.domin.empleos.Empleo;
import com.jcaa.hexagonal.core.domin.empleos.EmpleoId;

import java.util.List;
import java.util.Optional;

public interface EmpleoRepository {
    Empleo save(Empleo empleo);
    Optional<Empleo> findById(EmpleoId id);
    List<Empleo> findAll();
    void delete(EmpleoId id);
    boolean existsById(EmpleoId id);
}

