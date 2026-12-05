package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.CambiarEstadoUsuarioDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.model.enums.EstadoUsuario;

import java.util.List;

/**
 * Contrato del panel de usuarios: listar, perfil, aceptar/declinar/despedir y asignar bodega.
 *
 * Servicio de Usuario: el ADMIN lista usuarios y cambia su estado (aceptar, declinar, despedir)
 */
public interface UsuarioService {
    /** Lista usuarios filtrando por estado y bodega. */
    List<UsuarioResponseDto> listar(EstadoUsuario estado, Long bodegaId);
    /** Devuelve un usuario por id. */
    UsuarioResponseDto buscarId(Long id);

    /** Datos del usuario logueado (cualquier rol) */
    UsuarioResponseDto perfil();

    /** ACEPTAR devuelve el usuario activo; DECLINAR devuelve null porque el registro se elimina */
    UsuarioResponseDto cambiarEstado(Long id, CambiarEstadoUsuarioDto dto);

    /** Asigna o cambia la bodega de un usuario. */
    UsuarioResponseDto asignarBodega(Long id, Long bodegaId);
}
