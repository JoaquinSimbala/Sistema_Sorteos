package com.sistema.sorteos.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

@Component
public class FiltroJwt extends OncePerRequestFilter {

    private static final String NOMBRE_COOKIE_ACCESO = "ACCESS_TOKEN";

    private final ServicioJwt servicioJwt;
    private final UserDetailsService userDetailsService;
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FiltroJwt.class);

    public FiltroJwt(ServicioJwt servicioJwt, UserDetailsService userDetailsService) {
        this.servicioJwt = servicioJwt;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String token = obtenerTokenAcceso(request);

        if (token == null || token.isBlank()) {
            log.debug("No se encontro token de acceso en request {}: Authorization header present={}, ACCESS_TOKEN cookie present={}",
                    request.getRequestURI(),
                    request.getHeader("Authorization") != null,
                    WebUtils.getCookie(request, NOMBRE_COOKIE_ACCESO) != null);
            filterChain.doFilter(request, response);
            return;
        }

        if (!servicioJwt.esTokenValido(token)) {
            log.warn("Token de acceso invalido para request {}", request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        String dni = servicioJwt.obtenerDni(token);

        if (dni != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(dni);

            log.debug("Token valido, autenticando usuario dni={}", dni);

            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
            );
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }

    private String obtenerTokenAcceso(HttpServletRequest request) {
        String cabeceraAutorizacion = request.getHeader("Authorization");

        if (cabeceraAutorizacion != null && cabeceraAutorizacion.startsWith("Bearer ")) {
            return cabeceraAutorizacion.substring(7);
        }

        var cookieAcceso = WebUtils.getCookie(request, NOMBRE_COOKIE_ACCESO);
        return cookieAcceso != null ? cookieAcceso.getValue() : null;
    }
}
