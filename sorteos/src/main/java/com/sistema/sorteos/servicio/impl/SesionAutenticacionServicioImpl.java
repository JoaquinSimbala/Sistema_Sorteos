package com.sistema.sorteos.servicio.impl;

import com.sistema.sorteos.modelo.dto.RespuestaSesionDTO;
import com.sistema.sorteos.modelo.entidad.TokenRefrescoUsuario;
import com.sistema.sorteos.modelo.entidad.Usuario;
import com.sistema.sorteos.repositorio.TokenRefrescoUsuarioRepositorio;
import com.sistema.sorteos.seguridad.PropiedadesJwt;
import com.sistema.sorteos.seguridad.ServicioJwt;
import com.sistema.sorteos.servicio.SesionAutenticacionServicio;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SesionAutenticacionServicioImpl implements SesionAutenticacionServicio {

    private static final String NOMBRE_COOKIE_ACCESO = "ACCESS_TOKEN";
    private static final String NOMBRE_COOKIE_REFRESH = "REFRESH_TOKEN";

    private final TokenRefrescoUsuarioRepositorio tokenRefrescoUsuarioRepositorio;
    private final ServicioJwt servicioJwt;
    private final PropiedadesJwt propiedadesJwt;
    private final SecureRandom secureRandom = new SecureRandom();

    public SesionAutenticacionServicioImpl(
            TokenRefrescoUsuarioRepositorio tokenRefrescoUsuarioRepositorio,
            ServicioJwt servicioJwt,
            PropiedadesJwt propiedadesJwt
    ) {
        this.tokenRefrescoUsuarioRepositorio = tokenRefrescoUsuarioRepositorio;
        this.servicioJwt = servicioJwt;
        this.propiedadesJwt = propiedadesJwt;
    }

    @Override
    public RespuestaSesionDTO crearSesion(Usuario usuario, HttpServletResponse response) {
        emitirCookiesSesion(usuario, response);
        return construirRespuesta(usuario);
    }

    @Override
    public RespuestaSesionDTO renovarSesion(HttpServletRequest request, HttpServletResponse response) {
        String tokenRefresco = obtenerCookie(request, NOMBRE_COOKIE_REFRESH)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesion no disponible"));

        String hashToken = hashearToken(tokenRefresco);
        TokenRefrescoUsuario tokenGuardado = tokenRefrescoUsuarioRepositorio
                .findByHashTokenAndRevocadoFalseAndExpiracionAfter(hashToken, Instant.now())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesion expirada"));

        tokenGuardado.setRevocado(true);
        tokenGuardado.setRevocadoEn(Instant.now());
        tokenRefrescoUsuarioRepositorio.save(tokenGuardado);

        emitirCookiesSesion(tokenGuardado.getUsuario(), response);
        return construirRespuesta(tokenGuardado.getUsuario());
    }

    @Override
    public void cerrarSesion(HttpServletRequest request, HttpServletResponse response) {
        obtenerCookie(request, NOMBRE_COOKIE_REFRESH)
                .ifPresent(tokenRefresco -> tokenRefrescoUsuarioRepositorio.findByHashToken(hashearToken(tokenRefresco))
                        .ifPresent(tokenGuardado -> {
                            tokenGuardado.setRevocado(true);
                            tokenGuardado.setRevocadoEn(Instant.now());
                            tokenRefrescoUsuarioRepositorio.save(tokenGuardado);
                        }));

        agregarCookie(response, NOMBRE_COOKIE_ACCESO, "", 0, "/");
        agregarCookie(response, NOMBRE_COOKIE_REFRESH, "", 0, "/");
        // limpiar cookie CSRF para evitar tokens stale en cliente
        ResponseCookie csrfCookie = ResponseCookie.from("XSRF-TOKEN", "")
            .httpOnly(false)
            .secure(propiedadesJwt.isCookiesSeguras())
            .sameSite(propiedadesJwt.isCookiesSeguras() ? "None" : "Lax")
            .path("/")
            .maxAge(0)
            .build();
        response.addHeader(HttpHeaders.SET_COOKIE, csrfCookie.toString());
    }

    private void emitirCookiesSesion(Usuario usuario, HttpServletResponse response) {
        String accessToken = servicioJwt.generarTokenAcceso(usuario);
        String refreshToken = generarTokenRefresco();

        TokenRefrescoUsuario tokenGuardado = new TokenRefrescoUsuario();
        tokenGuardado.setUsuario(usuario);
        tokenGuardado.setHashToken(hashearToken(refreshToken));
        tokenGuardado.setExpiracion(Instant.now().plusMillis(propiedadesJwt.getExpiracionRefreshMs()));
        tokenGuardado.setRevocado(false);
        tokenRefrescoUsuarioRepositorio.save(tokenGuardado);

        agregarCookie(response, NOMBRE_COOKIE_ACCESO, accessToken, Math.toIntExact(propiedadesJwt.getExpiracionAccesoMs() / 1000), "/");
        // use path / so refresh cookie is available for all API paths and deletable consistently
        agregarCookie(response, NOMBRE_COOKIE_REFRESH, refreshToken, Math.toIntExact(propiedadesJwt.getExpiracionRefreshMs() / 1000), "/");
    }

    private RespuestaSesionDTO construirRespuesta(Usuario usuario) {
        return new RespuestaSesionDTO(usuario.getId(), usuario.getNombres(), usuario.getRol().name());
    }

    private void agregarCookie(HttpServletResponse response, String nombre, String valor, int maxAgeSegundos, String path) {
        ResponseCookie cookie = ResponseCookie.from(nombre, valor)
                .httpOnly(true)
                .secure(propiedadesJwt.isCookiesSeguras())
                .sameSite(propiedadesJwt.isCookiesSeguras() ? "None" : "Lax")
                .path(path)
                .maxAge(maxAgeSegundos)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private Optional<String> obtenerCookie(HttpServletRequest request, String nombreCookie) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }

        for (Cookie cookie : cookies) {
            if (nombreCookie.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                return Optional.of(cookie.getValue());
            }
        }

        return Optional.empty();
    }

    private String generarTokenRefresco() {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashearToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("No se pudo preparar el hash del token", ex);
        }
    }
}