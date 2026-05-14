package com.sistema.sorteos.controlador;

import com.sistema.sorteos.modelo.dto.RespuestaAutenticacionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudInicioSesionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudRegistroUsuarioDTO;
import com.sistema.sorteos.modelo.entidad.Usuario;
import com.sistema.sorteos.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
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

    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaAutenticacionDTO registrar(@Valid @RequestBody SolicitudRegistroUsuarioDTO solicitud) {
        return usuarioServicio.registrarUsuario(solicitud);
    }

    @PostMapping("/iniciar-sesion")
    public RespuestaAutenticacionDTO iniciarSesion(@Valid @RequestBody SolicitudInicioSesionDTO solicitud) {
        return usuarioServicio.iniciarSesion(solicitud);
    }

    @GetMapping("/perfil")
    public Map<String, Object> obtenerPerfil(org.springframework.security.core.Authentication autenticacion) {
        Usuario usuario = usuarioServicio.obtenerPerfilPorDni(autenticacion.getName());
        return Map.of(
                "id", usuario.getId(),
                "dni", usuario.getDni(),
                "nombres", usuario.getNombres(),
                "celular", usuario.getCelular(),
                "rol", usuario.getRol().name()
        );
    }
}
