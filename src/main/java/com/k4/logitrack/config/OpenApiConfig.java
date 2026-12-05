package com.k4.logitrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configura Swagger/OpenAPI: título, descripción, grupos de endpoints y el esquema bearerAuth.
 *
 * Configuracion de Swagger/OpenAPI 3 con el boton Authorize (bearerAuth)
 */
//http://localhost:8080/swagger-ui/index.html
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("API LogiTrack - Gestion y auditoria de bodegas")
                        .description("""
                                API REST de LogiTrack S.A. para un almacen de consolas y videojuegos \
                                (PlayStation, Nintendo, Xbox). Controla bodegas por sede, inventario, \
                                movimientos (ENTRADA, SALIDA, TRANSFERENCIA) y audita cada cambio.

                                **Como probar:** 1) POST /auth/login con admin@logitrack.com  2) copiar el token \
                                3) boton **Authorize** y pegarlo (sin la palabra Bearer).""")
                        .version("v1.0")
                        .contact(new Contact().name("John Faver Calderon").url("https://github.com/Johncalderonb")))
                //Orden en que aparecen los grupos en Swagger
                .tags(List.of(
                        new Tag().name("Autenticacion"),
                        new Tag().name("Usuarios"),
                        new Tag().name("Departamentos"),
                        new Tag().name("Ciudades"),
                        new Tag().name("Categorias"),
                        new Tag().name("Bodegas"),
                        new Tag().name("Productos"),
                        new Tag().name("Movimientos"),
                        new Tag().name("Inventario"),
                        new Tag().name("Auditoria"),
                        new Tag().name("Reportes")))
                //Boton Authorize para pegar el token JWT
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
