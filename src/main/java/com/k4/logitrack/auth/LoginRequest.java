package com.k4.logitrack.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Cuerpo del login: correo y contraseña.
 *
 * Cuerpo del login: correo y contrasena
 */
@Schema(description = "Credenciales de acceso")
public record LoginRequest(
        @Schema(example = "admin@logitrack.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        String correo,

        @Schema(example = "Admin2026*")
        @NotBlank(message = "La contrasena es obligatoria")
        String contrasena
) {
}
