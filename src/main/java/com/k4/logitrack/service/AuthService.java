package com.k4.logitrack.service;

import com.k4.logitrack.auth.AuthResponse;
import com.k4.logitrack.auth.LoginRequest;
import com.k4.logitrack.auth.RegisterRequest;
import com.k4.logitrack.auth.RegisterResponse;

/**
 * Contrato de login (genera el JWT) y registro de usuarios.
 *
 * Contrato de autenticacion: login con token y registro de nuevas solicitudes
 */
public interface AuthService {
    /** Valida las credenciales y el estado del usuario; si está ACTIVO devuelve el token JWT. */
    AuthResponse login(LoginRequest request);
    /** Registra un usuario nuevo en estado PENDIENTE. */
    RegisterResponse registrar(RegisterRequest request);
}
