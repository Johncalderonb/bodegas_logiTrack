package com.k4.logitrack.config;

import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.security.JwtFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Seguridad sin sesión (stateless): rutas públicas, filtro JWT, CORS, respuestas 401/403 en JSON
 * y PasswordEncoder BCrypt.
 *
 * Rutas publicas (/auth/login, /auth/register y Swagger), todo lo demas exige token JWT.
 */
//Los roles (ADMIN / EMPLEADO) se validan en los services y en el menu del frontend
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final ObjectMapper objectMapper;

    //Origenes del frontend (Live Server), definidos en application.properties
    @Value("${app.cors.origins}")
    private String origenesPermitidos;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(origenesPermitidos.split(",")).map(String::trim).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                //API REST con JWT: sin sesiones ni formularios, por eso no se usa CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login", "/auth/register").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                //401 en JSON cuando no hay token, es invalido, expiro o el usuario ya no esta ACTIVO
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) ->
                                escribirError(response, HttpStatus.UNAUTHORIZED,
                                        "Debe iniciar sesion: token ausente, invalido o expirado", "UNAUTHORIZED"))
                        .accessDeniedHandler((request, response, e) ->
                                escribirError(response, HttpStatus.FORBIDDEN,
                                        "No tiene permiso para esta accion", "ACCESS_DENIED")))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    //BCrypt: las contrasenas nunca se guardan en texto plano
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //Los errores de seguridad ocurren antes de llegar al controller, por eso no pasan por el GlobalExceptionHandler
    private void escribirError(HttpServletResponse response, HttpStatus status, String mensaje, String codigo)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(), status.value(), mensaje, codigo);
        response.getWriter().write(objectMapper.writeValueAsString(error));
    }
}
