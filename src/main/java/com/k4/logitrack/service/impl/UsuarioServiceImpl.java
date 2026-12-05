package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.CambiarEstadoUsuarioDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.UsuarioMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.UsuarioRepository;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Panel de usuarios: aceptar exige bodega para empleados, declinar borra la solicitud pendiente,
 * despedir pasa a INACTIVO. Nadie puede cambiar su propio estado.
 */
@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioMapper usuarioMapper;
    private final UsuarioActual usuarioActual;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDto> listar(EstadoUsuario estado, Long bodegaId) {
        usuarioActual.exigirAdmin();
        List<Usuario> usuarios;
        if (estado != null) usuarios = usuarioRepository.findByEstado(estado);
        else if (bodegaId != null) usuarios = usuarioRepository.findByBodegaId(bodegaId);
        else usuarios = usuarioRepository.findAll();
        return usuarios.stream().map(usuarioMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDto buscarId(Long id) {
        usuarioActual.exigirAdmin();
        return usuarioMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDto perfil() {
        return usuarioMapper.entityToDto(usuarioActual.obtener());
    }

    @Override
    @Transactional
    public UsuarioResponseDto cambiarEstado(Long id, CambiarEstadoUsuarioDto dto) {
        Usuario admin = usuarioActual.exigirAdmin();
        Usuario usuario = buscarEntidad(id);
        if (usuario.getId().equals(admin.getId()))
            throw new BusinessException("No puede cambiar el estado de su propio usuario");

        switch (dto.accion()) {
            case ACEPTAR -> {
                if (usuario.getEstado() == EstadoUsuario.ACTIVO)
                    throw new BusinessException("El usuario ya esta ACTIVO");
                //El EMPLEADO necesita una bodega: la que llega en el body o la que ya tenia
                if (dto.bodegaId() != null) usuario.setBodega(buscarBodega(dto.bodegaId()));
                if (usuario.getRol() == Rol.EMPLEADO && usuario.getBodega() == null)
                    throw new BusinessException("Para aceptar un EMPLEADO debe asignarle una bodega (bodegaId)");
                usuario.setEstado(EstadoUsuario.ACTIVO);
            }
            case DECLINAR -> {
                if (usuario.getEstado() != EstadoUsuario.PENDIENTE)
                    throw new BusinessException("Solo se pueden declinar solicitudes PENDIENTES");
                usuarioRepository.delete(usuario);
                return null;
            }
            case DESPEDIR -> {
                if (usuario.getEstado() != EstadoUsuario.ACTIVO)
                    throw new BusinessException("Solo se puede despedir a un usuario ACTIVO");
                usuario.setEstado(EstadoUsuario.INACTIVO);
            }
        }
        return usuarioMapper.entityToDto(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponseDto asignarBodega(Long id, Long bodegaId) {
        usuarioActual.exigirAdmin();
        Usuario usuario = buscarEntidad(id);
        usuario.setBodega(buscarBodega(bodegaId));
        return usuarioMapper.entityToDto(usuarioRepository.save(usuario));
    }

    private Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }

    private Bodega buscarBodega(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega", id));
    }
}
