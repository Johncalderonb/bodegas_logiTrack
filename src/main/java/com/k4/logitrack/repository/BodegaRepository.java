package com.k4.logitrack.repository;

import com.k4.logitrack.model.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Bodegas filtradas por ciudad o departamento.
 */
@Repository
public interface BodegaRepository extends JpaRepository<Bodega, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    java.util.Optional<Bodega> findByNombreIgnoreCase(String nombre);

    //Filtro por sede: bodegas de una ciudad
    List<Bodega> findByCiudadId(Long ciudadId);

    //No se elimina una ciudad que tenga bodegas
    boolean existsByCiudadId(Long ciudadId);

    //Filtro por sede: bodegas de un departamento (navega Bodega -> Ciudad -> Departamento)
    List<Bodega> findByCiudadDepartamentoId(Long departamentoId);
}
