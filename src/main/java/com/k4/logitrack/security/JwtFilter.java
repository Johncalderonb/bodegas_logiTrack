package com.k4.logitrack.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que se ejecuta una vez por petición: lee el header Authorization: Bearer, valida el
 * token y autentica al usuario si está ACTIVO.
 *
 * Lee el header Authorization: Bearer <token> en cada peticion y autentica al usuario.
 */
//OncePerRequestFilter: garantiza que se ejecute una sola vez por peticion
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UsuarioDetailsService usuarioDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String correo = jwtService.validarToken(header.substring(7));
            if (correo != null) {
                try {
                    UserDetails usuario = usuarioDetailsService.loadUserByUsername(correo);
                    //Ademas de un token valido, el usuario debe seguir ACTIVO
                    if (usuario.isEnabled()) {
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                usuario.getUsername(), null, usuario.getAuthorities());
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                } catch (UsernameNotFoundException e) {
                    //El usuario del token ya no existe: la peticion sigue sin autenticar y responde 401
                }
            }
        }
        chain.doFilter(request, response);
    }
}
