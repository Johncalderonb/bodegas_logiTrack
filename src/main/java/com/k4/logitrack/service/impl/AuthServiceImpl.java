package com.k4.logitrack.service.impl;

import com.k4.logitrack.auth.AuthResponse;
import com.k4.logitrack.auth.LoginRequest;
import com.k4.logitrack.auth.RegisterRequest;
import com.k4.logitrack.auth.RegisterResponse;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.LoginException;
import com.k4.logitrack.mapper.UsuarioMapper;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.repository.UsuarioRepository;
import com.k4.logitrack.security.JwtService;
import com.k4.logitrack.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Valida credenciales con BCrypt, revisa el estado del usuario y devuelve el JWT con uno de los 4
 * mensajes de login. El registro deja al usuario PENDIENTE.
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper usuarioMapper;

    //Los 4 resultados posibles del login:
    //1. Correo o contrasena incorrectos -> 401
    //2. PENDIENTE  -> 403 "Su solicitud se encuentra en aprobacion"
    //3. ACTIVO     -> 200 "Login exitoso" + token
    //4. INACTIVO   -> 403 "Ya no tiene acceso: usuario desvinculado"
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(request.contrasena(), u.getContrasena()))
                //Mismo mensaje si falla el correo o la contrasena: no se revela cual de los dos existe
                .orElseThrow(() -> new LoginException("Usuario o contrasena incorrectos",
                        "BAD_CREDENTIALS", HttpStatus.UNAUTHORIZED));

        switch (usuario.getEstado()) {
            case PENDIENTE -> throw new LoginException("Su solicitud se encuentra en aprobacion",
                    "USER_PENDING", HttpStatus.FORBIDDEN);
            case INACTIVO -> throw new LoginException("Ya no tiene acceso: usuario desvinculado",
                    "USER_INACTIVE", HttpStatus.FORBIDDEN);
            case ACTIVO -> { }
        }

        String nombreCompleto = usuario.getNombre() + " " + usuario.getApellido();
        String token = jwtService.generarToken(usuario.getCorreo(), usuario.getRol().name(), nombreCompleto);
        return new AuthResponse(token, "Bearer", jwtService.getExpiracionMinutos(), "Login exitoso",
                usuario.getId(), nombreCompleto, usuario.getCorreo(), usuario.getRol(),
                usuario.getBodega() != null ? usuario.getBodega().getId() : null,
                usuario.getBodega() != null ? usuario.getBodega().getNombre() : null);
    }

    @Override
    @Transactional
    public RegisterResponse registrar(RegisterRequest request) {
        String correo = request.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo))
            throw new BusinessException("Ya existe un usuario registrado con el correo " + correo);
        //BCrypt: la contrasena se guarda encriptada
        Usuario usuario = usuarioMapper.dtoToEntity(request, passwordEncoder.encode(request.contrasena()));
        Usuario guardado = usuarioRepository.save(usuario);
        return new RegisterResponse("Registro exitoso. Su solicitud se encuentra en aprobacion",
                usuarioMapper.entityToDto(guardado));
    }
}
