package com.k4.logitrack.config;

import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import com.k4.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Al arrancar, crea el administrador por defecto si no existe ninguno.
 *
 * Crea el administrador inicial la primera vez que arranca la app.
 */
//Es necesario porque los usuarios que se registran quedan PENDIENTE y alguien debe aprobarlos.
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${logitrack.admin.correo}")
    private String correoAdmin;

    @Value("${logitrack.admin.password}")
    private String passwordAdmin;

    @Override
    public void run(String... args) {
        if (usuarioRepository.existsByRol(Rol.ADMIN)) return;
        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setApellido("LogiTrack");
        admin.setDireccion("Sede principal");
        admin.setRol(Rol.ADMIN);
        admin.setCorreo(correoAdmin);
        admin.setContrasena(passwordEncoder.encode(passwordAdmin));
        admin.setEstado(EstadoUsuario.ACTIVO);
        admin.setFechaRegistro(LocalDateTime.now());
        usuarioRepository.save(admin);
        System.out.println("Administrador inicial creado: " + correoAdmin);
    }
}
