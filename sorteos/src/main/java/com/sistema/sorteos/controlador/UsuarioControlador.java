package com.sistema.sorteos.controlador;

import com.sistema.sorteos.modelo.dto.RespuestaSesionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudInicioSesionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudRegistroUsuarioDTO;
import com.sistema.sorteos.modelo.entidad.Usuario;
import com.sistema.sorteos.servicio.UsuarioServicio;
import com.sistema.sorteos.servicio.SesionAutenticacionServicio;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;
    private final SesionAutenticacionServicio sesionAutenticacionServicio;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UsuarioControlador.class);

    public UsuarioControlador(UsuarioServicio usuarioServicio, SesionAutenticacionServicio sesionAutenticacionServicio) {
        this.usuarioServicio = usuarioServicio;
        this.sesionAutenticacionServicio = sesionAutenticacionServicio;
    }

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaSesionDTO registrar(
            @Valid @RequestBody SolicitudRegistroUsuarioDTO solicitud,
            HttpServletResponse response
    ) {
        Usuario usuario = usuarioServicio.registrarUsuario(solicitud);
        return sesionAutenticacionServicio.crearSesion(usuario, response);
    }

    @PostMapping("/iniciar-sesion")
    public RespuestaSesionDTO iniciarSesion(
            @Valid @RequestBody SolicitudInicioSesionDTO solicitud,
            HttpServletResponse response
    ) {
        log.info("Peticion iniciar-sesion para DNI={}", solicitud.dni());
        Usuario usuario = usuarioServicio.iniciarSesion(solicitud);
        log.info("Usuario autenticado: id={}, dni={}", usuario.getId(), usuario.getDni());
        return sesionAutenticacionServicio.crearSesion(usuario, response);
    }

    @PostMapping("/renovar-sesion")
    public RespuestaSesionDTO renovarSesion(HttpServletRequest request, HttpServletResponse response) {
        return sesionAutenticacionServicio.renovarSesion(request, response);
    }

    @PostMapping("/cerrar-sesion")
    public ResponseEntity<Void> cerrarSesion(HttpServletRequest request, HttpServletResponse response) {
        log.info("Peticion cerrar-sesion desde {}", request.getRemoteAddr());
        if (request.getCookies() != null) {
            for (jakarta.servlet.http.Cookie c : request.getCookies()) {
                log.debug("Cookie en request: {}={}", c.getName(), c.getValue());
            }
        }
        sesionAutenticacionServicio.cerrarSesion(request, response);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/perfil")
    public Map<String, Object> obtenerPerfil(org.springframework.security.core.Authentication autenticacion) {
        try {
            log.info("Obtener perfil, autenticacion principal={}", autenticacion == null ? null : autenticacion.getName());
        } catch (Exception e) {
            log.warn("No se pudo leer principal de autenticacion: {}", e.toString());
        }

        Usuario usuario = usuarioServicio.obtenerPerfilPorDni(autenticacion == null ? "" : autenticacion.getName());
        return Map.of(
                "id", usuario.getId(),
                "dni", usuario.getDni(),
                "nombres", usuario.getNombres(),
                "celular", usuario.getCelular(),
                "rol", usuario.getRol().name()
        );
    }
}
