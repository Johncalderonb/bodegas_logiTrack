package com.k4.logitrack.dto.request;

import com.k4.logitrack.model.enums.AccionUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Cuerpo de PATCH /api/usuarios/{id}/estado: la acción (ACEPTAR, DECLINAR, DESPEDIR) y la bodega
 * cuando se acepta un empleado.
 *
 * Accion del ADMIN sobre un usuario: ACEPTAR (ACTIVO), DECLINAR (se elimina) o DESPEDIR
 * (INACTIVO); y la bodega asignada
 */
@Schema(description = "Accion del administrador sobre una solicitud o un usuario")
public record CambiarEstadoUsuarioDto(
        @Schema(description = "ACEPTAR, DECLINAR o DESPEDIR", example = "ACEPTAR")
        @NotNull(message = "La accion es obligatoria (ACEPTAR, DECLINAR o DESPEDIR)")
        AccionUsuario accion,

        @Schema(description = "Bodega asignada al aceptar (obligatoria para EMPLEADO)", example = "1", nullable = true)
        @Positive(message = "El id de la bodega debe ser positivo")
        Long bodegaId
) {
}
