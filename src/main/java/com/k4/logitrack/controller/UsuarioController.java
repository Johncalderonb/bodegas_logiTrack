package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.AsignarBodegaDto;
import com.k4.logitrack.dto.request.CambiarEstadoUsuarioDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints /api/usuarios: panel de administración y perfil del usuario autenticado.
 *
 * /api/usuarios: el ADMIN lista usuarios y cambia su estado
 */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Panel del administrador: aprobar, declinar y despedir usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    //http://localhost:8080/api/usuarios?estado=PENDIENTE
    @Operation(summary = "Listar usuarios (ADMIN)", description = "Filtro opcional por estado (PENDIENTE, ACTIVO, INACTIVO) o bodega.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDto>> listar(
            @Parameter(description = "PENDIENTE, ACTIVO o INACTIVO") @RequestParam(required = false) EstadoUsuario estado,
            @Parameter(description = "Usuarios de una bodega") @RequestParam(required = false) Long bodegaId) {
        return ResponseEntity.ok(usuarioService.listar(estado, bodegaId));
    }

    //http://localhost:8080/api/usuarios/perfil
    @Operation(summary = "Mi perfil", description = "Datos del usuario logueado (cualquier rol).")
    @ApiResponse(responseCode = "200", description = "Usuario de la sesion")
    @GetMapping("/perfil")
    public ResponseEntity<UsuarioResponseDto> perfil() {
        return ResponseEntity.ok(usuarioService.perfil());
    }

    @Operation(summary = "Buscar usuario por id (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarId(id));
    }

    //http://localhost:8080/api/usuarios/5/estado   Body: { "accion": "ACEPTAR", "bodegaId": 1 }
    @Operation(summary = "Aceptar, declinar o despedir (ADMIN)",
            description = "ACEPTAR: PENDIENTE/INACTIVO -> ACTIVO (EMPLEADO requiere bodegaId). "
                    + "DECLINAR: elimina la solicitud PENDIENTE. DESPEDIR: ACTIVO -> INACTIVO.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "Accion no valida para el estado actual",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuario o bodega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstadoUsuarioDto dto) {
        UsuarioResponseDto usuario = usuarioService.cambiarEstado(id, dto);
        if (usuario == null) return ResponseEntity.ok(Map.of("mensaje", "Solicitud declinada y eliminada"));
        return ResponseEntity.ok(usuario);
    }

    //http://localhost:8080/api/usuarios/5/bodega   Body: { "bodegaId": 2 }
    @Operation(summary = "Asignar o cambiar la bodega de un usuario (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega asignada"),
            @ApiResponse(responseCode = "404", description = "Usuario o bodega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PatchMapping("/{id}/bodega")
    public ResponseEntity<UsuarioResponseDto> asignarBodega(@PathVariable Long id, @Valid @RequestBody AsignarBodegaDto dto) {
        return ResponseEntity.ok(usuarioService.asignarBodega(id, dto.bodegaId()));
    }
}
