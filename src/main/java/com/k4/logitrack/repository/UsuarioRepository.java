package com.k4.logitrack.repository;

import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Usuarios por correo, estado o bodega; usado por el login y el panel de administración.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    //Login: se busca el usuario por correo
    Optional<Usuario> findByCorreo(String correo);

    //Registro: evita correos repetidos
    boolean existsByCorreo(String correo);

    //DataInitializer: crea el admin inicial solo si no hay ninguno
    boolean existsByRol(Rol rol);

    Optional<Usuario> findFirstByRolOrderByIdAsc(Rol rol);

    //Panel admin: usuarios PENDIENTE, ACTIVO o INACTIVO
    List<Usuario> findByEstado(EstadoUsuario estado);

    //Empleados asignados a una bodega
    List<Usuario> findByBodegaId(Long bodegaId);

    //No se elimina una bodega que tenga empleados asignados
    boolean existsByBodegaId(Long bodegaId);

    //Indicador del dashboard: solicitudes por aprobar
    long countByEstado(EstadoUsuario estado);
}
