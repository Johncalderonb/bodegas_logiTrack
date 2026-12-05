package com.k4.logitrack.repository;

import com.k4.logitrack.model.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Acceso a datos de departamentos.
 */
@Repository
public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {

    //Para validar que no se repita el nombre del departamento
    Optional<Departamento> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}
