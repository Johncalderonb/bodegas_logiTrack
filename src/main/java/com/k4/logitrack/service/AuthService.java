package com.k4.logitrack.service;

import com.k4.logitrack.auth.AuthResponse;
import com.k4.logitrack.auth.LoginRequest;
import com.k4.logitrack.auth.RegisterRequest;
import com.k4.logitrack.auth.RegisterResponse;

//Contrato de autenticacion: login con token y registro de nuevas solicitudes
public interface AuthService {
    AuthResponse login(LoginRequest request);
    RegisterResponse registrar(RegisterRequest request);
}
