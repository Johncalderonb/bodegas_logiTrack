package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.CambiarEstadoUsuarioDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.model.enums.EstadoUsuario;

import java.util.List;

//Servicio de Usuario: el ADMIN lista usuarios y cambia su estado (aceptar, declinar, despedir)
public interface UsuarioService {
    List<UsuarioResponseDto> listar(EstadoUsuario estado, Long bodegaId);
    UsuarioResponseDto buscarId(Long id);

    //Datos del usuario logueado (cualquier rol)
    UsuarioResponseDto perfil();

    //ACEPTAR devuelve el usuario activo; DECLINAR devuelve null porque el registro se elimina
    UsuarioResponseDto cambiarEstado(Long id, CambiarEstadoUsuarioDto dto);

    UsuarioResponseDto asignarBodega(Long id, Long bodegaId);
}
