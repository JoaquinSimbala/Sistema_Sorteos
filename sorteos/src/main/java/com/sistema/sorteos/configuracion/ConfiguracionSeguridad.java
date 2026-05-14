package com.sistema.sorteos.configuracion;

import com.sistema.sorteos.seguridad.FiltroJwt;
import com.sistema.sorteos.seguridad.PropiedadesJwt;
import com.sistema.sorteos.seguridad.ServicioDetallesUsuario;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class ConfiguracionSeguridad {

    @Value("${app.cors.origenes:http://localhost:5173}")
    private String origenesCors;

    @Bean
    public SecurityFilterChain filtroSeguridad(
            HttpSecurity http,
            FiltroJwt filtroJwt,
            AuthenticationProvider authenticationProvider,
            CookieCsrfTokenRepository csrfTokenRepository
    ) throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokenRepository)
                .ignoringRequestMatchers("/api/usuarios/iniciar-sesion", "/api/usuarios/registrar")
            )
                .cors(cors -> {})
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/seguridad/csrf").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/sorteos").permitAll()
                        .requestMatchers("/api/usuarios/iniciar-sesion", "/api/usuarios/registrar", "/api/usuarios/renovar-sesion", "/api/usuarios/cerrar-sesion").permitAll()
                        .requestMatchers("/api/publico/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider proveedorAutenticacion(
            ServicioDetallesUsuario servicioDetallesUsuario,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(servicioDetallesUsuario);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager administradorAutenticacion(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository(PropiedadesJwt propiedadesJwt) {
        CookieCsrfTokenRepository repositorio = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repositorio.setCookiePath("/");
        repositorio.setCookieCustomizer(cookie -> cookie
                .httpOnly(false)
                .secure(propiedadesJwt.isCookiesSeguras())
                .sameSite(propiedadesJwt.isCookiesSeguras() ? "None" : "Lax")
                .path("/")
        );
        return repositorio;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracion = new CorsConfiguration();
        List<String> origenes = Arrays.stream(origenesCors.split(","))
            .map(String::trim)
            .filter(valor -> !valor.isBlank())
            .collect(Collectors.toList());

        configuracion.setAllowedOriginPatterns(origenes);
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("*"));
        configuracion.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuracion);
        return source;
    }
}
