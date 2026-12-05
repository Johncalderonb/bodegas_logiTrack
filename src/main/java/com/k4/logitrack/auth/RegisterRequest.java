package com.k4.logitrack.auth;

import com.k4.logitrack.model.enums.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * Cuerpo del registro: nombre, apellido, dirección, rol, correo y contraseña (letras y números).
 *
 * Cuerpo del registro: nombre, apellido, direccion, rol, correo, contrasena. El usuario queda
 * PENDIENTE
 */
@Schema(description = "Solicitud de registro (queda PENDIENTE hasta que el administrador la apruebe)")
public record RegisterRequest(
        @Schema(example = "Laura")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        String nombre,

        @Schema(example = "Gomez")
        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
        String apellido,

        @Schema(example = "Calle 10 # 20-30, Bucaramanga")
        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 100, message = "La direccion no puede superar 100 caracteres")
        String direccion,

        @Schema(description = "ADMIN o EMPLEADO", example = "EMPLEADO")
        @NotNull(message = "El rol es obligatorio (ADMIN o EMPLEADO)")
        Rol rol,

        @Schema(example = "laura.gomez@logitrack.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @Schema(description = "Minimo 8 caracteres, con al menos una letra y un numero", example = "Laura2026*")
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 60, message = "La contrasena debe tener entre 8 y 60 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "La contrasena debe tener al menos una letra y un numero")
        String contrasena
) {
}
