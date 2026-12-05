package com.k4.logitrack.auth;

import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints públicos /auth/login y /auth/register (sin token).
 *
 * /auth/login (valida credenciales y estado: 4 mensajes) y /auth/register (queda PENDIENTE). Son
 * los unicos endpoints publicos
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Login con JWT y registro de nuevos usuarios")
@SecurityRequirements //Publicos: Swagger no pide el token aqui
public class AuthController {
    private final AuthService authService;

    //POST http://localhost:8080/auth/login
    @Operation(summary = "Iniciar sesion",
            description = "Devuelve el token JWT. Copiarlo y pegarlo en Authorize (Swagger) o en Authorization > Bearer Token (Postman).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login exitoso: token, rol y bodega"),
            @ApiResponse(responseCode = "401", description = "Usuario o contrasena incorrectos (BAD_CREDENTIALS)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Solicitud en aprobacion (USER_PENDING) o usuario desvinculado (USER_INACTIVE)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    //POST http://localhost:8080/auth/register
    @Operation(summary = "Registrarse", description = "La cuenta queda PENDIENTE hasta que el administrador la acepte.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitud registrada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o correo ya registrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }
}
