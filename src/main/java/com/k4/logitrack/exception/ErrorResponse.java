package com.k4.logitrack.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Formato único de error que devuelve toda la API: timestamp, status, message y errorCode.
 *
 * {
 *     "timestamp": 2026-12-04T20:00:00,
 *     "status": 404,
 *     "message": "Departamento no encontrado",
 *     "errorCode": "RESOURCE_NOT_FOUND"
 * }
 */
@Schema(description = "Respuesta de error que devuelve el GlobalExceptionHandler")
public record ErrorResponse(
        @Schema(example = "2026-12-04T20:00:00") LocalDateTime timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Departamento con id 9 no encontrado") String message,
        @Schema(example = "RESOURCE_NOT_FOUND") String errorCode
) {
}
