package com.sistema.sorteos.servicio.impl;

import com.sistema.sorteos.modelo.dto.SolicitudInicioSesionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudRegistroUsuarioDTO;
import com.sistema.sorteos.modelo.entidad.RolUsuario;
import com.sistema.sorteos.modelo.entidad.Usuario;
import com.sistema.sorteos.repositorio.UsuarioRepositorio;
import com.sistema.sorteos.servicio.UsuarioServicio;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioServicioImpl implements UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public UsuarioServicioImpl(
            UsuarioRepositorio usuarioRepositorio,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager
    ) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Usuario registrarUsuario(SolicitudRegistroUsuarioDTO solicitud) {
        if (usuarioRepositorio.existsByDni(solicitud.dni())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El DNI ya esta registrado");
        }

        String celularNormalizado = null;
        if (solicitud.celular() != null) {
            String valorCelular = solicitud.celular().trim();
            if (!valorCelular.isBlank()) {
                celularNormalizado = valorCelular;
            }
        }

        Usuario usuario = new Usuario();
        usuario.setDni(solicitud.dni());
        usuario.setNombres(solicitud.nombres());
        usuario.setCelular(celularNormalizado);
        usuario.setContrasena(passwordEncoder.encode(solicitud.contrasena()));
        usuario.setRol(RolUsuario.USUARIO);
        usuario.setActivo(true);

        Usuario guardado = usuarioRepositorio.save(usuario);
        return guardado;
    }

    @Override
    public Usuario iniciarSesion(SolicitudInicioSesionDTO solicitud) {
        String dniNormalizado = solicitud.dni().trim();

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(dniNormalizado, solicitud.contrasena())
        );

        return usuarioRepositorio.findByDni(dniNormalizado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));
    }

    @Override
    public Usuario obtenerPerfilPorDni(String dni) {
        return usuarioRepositorio.findByDni(dni)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
