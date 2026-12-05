package com.k4.logitrack.security;

import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Carga el usuario por correo para Spring Security; solo los usuarios ACTIVO quedan habilitados.
 *
 * Carga el usuario por correo para Spring Security.
 */
//Solo los ACTIVOS quedan habilitados: si el admin despide a alguien, su token deja de servir de inmediato
@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getContrasena())
                .roles(usuario.getRol().name())
                .disabled(usuario.getEstado() != EstadoUsuario.ACTIVO)
                .build();
    }
}
