package com.k4.logitrack.repository;

import com.k4.logitrack.model.Producto;
import com.k4.logitrack.model.enums.Plataforma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Productos filtrados por nombre, categoría y plataforma; búsqueda por SKU.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    //El producto se crea una sola vez: el SKU es unico
    Optional<Producto> findBySku(String sku);

    boolean existsBySku(String sku);

    List<Producto> findByCategoriaId(Long categoriaId);

    //No se elimina una categoria que tenga productos
    boolean existsByCategoriaId(Long categoriaId);

    //PLAYSTATION, NINTENDO, XBOX o MULTIPLATAFORMA
    List<Producto> findByPlataforma(Plataforma plataforma);

    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    //Filtro combinado del catalogo: los parametros null se ignoran
    @Query("""
            SELECT p FROM Producto p
            WHERE (:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
              AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId)
              AND (:plataforma IS NULL OR p.plataforma = :plataforma)
            ORDER BY p.nombre
            """)
    List<Producto> filtrar(@Param("nombre") String nombre,
                           @Param("categoriaId") Long categoriaId,
                           @Param("plataforma") Plataforma plataforma);
}
