package com.sistema.sorteos.seguridad;

import com.sistema.sorteos.modelo.entidad.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class ServicioJwt {

    private final PropiedadesJwt propiedadesJwt;

    public ServicioJwt(PropiedadesJwt propiedadesJwt) {
        this.propiedadesJwt = propiedadesJwt;
    }

    public String generarTokenAcceso(Usuario usuario) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + propiedadesJwt.getExpiracionAccesoMs());

        return Jwts.builder()
                .subject(usuario.getDni())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(obtenerClave())
                .compact();
    }

    public String obtenerDni(String token) {
        return obtenerClaims(token).getSubject();
    }

    public boolean esTokenValido(String token) {
        try {
            obtenerClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public Date obtenerFechaExpiracion(String token) {
        return obtenerClaims(token).getExpiration();
    }

    private Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(obtenerClave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey obtenerClave() {
        return Keys.hmacShaKeyFor(propiedadesJwt.getSecreto().getBytes(StandardCharsets.UTF_8));
    }
}
