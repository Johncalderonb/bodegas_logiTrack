package com.k4.logitrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * Genera y valida tokens JWT firmados con HS256 (correo como subject, rol y nombre como claims).
 *
 * Genera y valida el token JWT (incluye el rol del usuario)
 */
@Service
public class JwtService {

    //La clave y la duracion vienen de application.properties (variables JWT_SECRET y JWT_EXPIRACION)
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiracion-minutos}")
    private long expiracionMinutos;

    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    //subject = correo; claims extra: rol y nombre (el frontend los puede leer sin otra peticion)
    public String generarToken(String correo, String rol, String nombre) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(correo)
                .claim("rol", rol)
                .claim("nombre", nombre)
                .setIssuedAt(new Date(ahora))
                .setExpiration(new Date(ahora + expiracionMinutos * 60 * 1000))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    //Devuelve el correo si el token es valido y no ha expirado; null en cualquier otro caso
    public String validarToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }
}
