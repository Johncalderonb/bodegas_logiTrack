package com.k4.logitrack.security;

import com.k4.logitrack.exception.AccesoDenegadoException;
import com.k4.logitrack.exception.LoginException;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.Rol;
import com.k4.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Da acceso al usuario autenticado desde los servicios: correo, entidad, si es ADMIN y
 * exigirAdmin().
 *
 * Devuelve el usuario logueado (desde el token) para registrar movimientos, filtrar por su bodega
 * y guardar quien hizo cada auditoria
 */
@Component
@RequiredArgsConstructor
public class UsuarioActual {
    private final UsuarioRepository usuarioRepository;

    //Correo del usuario logueado, o null si nadie ha iniciado sesion
    public String correo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) return null;
        return auth.getName();
    }

    public Usuario obtener() {
        String correo = correo();
        if (correo == null)
            throw new LoginException("Debe iniciar sesion", "UNAUTHORIZED", HttpStatus.UNAUTHORIZED);
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new LoginException("El usuario de la sesion no existe", "UNAUTHORIZED",
                        HttpStatus.UNAUTHORIZED));
    }

    public boolean esAdmin(Usuario usuario) {
        return usuario.getRol() == Rol.ADMIN;
    }

    //Para las acciones exclusivas del administrador (aprobar usuarios, anular movimientos...)
    public Usuario exigirAdmin() {
        Usuario usuario = obtener();
        if (!esAdmin(usuario)) throw new AccesoDenegadoException("Solo el administrador puede realizar esta accion");
        return usuario;
    }
}
