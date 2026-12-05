package com.k4.logitrack.repository;

import com.k4.logitrack.model.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Ciudades por departamento y validación de nombres repetidos.
 */
@Repository
public interface CiudadRepository extends JpaRepository<Ciudad, Long> {

    //Ciudades de un departamento (para los select encadenados del frontend)
    List<Ciudad> findByDepartamentoId(Long departamentoId);

    //No se elimina un departamento que tenga ciudades
    boolean existsByDepartamentoId(Long departamentoId);

    boolean existsByNombreIgnoreCaseAndDepartamentoId(String nombre, Long departamentoId);
}
