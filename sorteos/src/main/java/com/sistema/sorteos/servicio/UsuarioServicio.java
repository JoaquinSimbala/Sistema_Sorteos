package com.sistema.sorteos.servicio;

import com.sistema.sorteos.modelo.dto.RespuestaAutenticacionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudInicioSesionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudRegistroUsuarioDTO;
import com.sistema.sorteos.modelo.entidad.Usuario;

public interface UsuarioServicio {

    RespuestaAutenticacionDTO registrarUsuario(SolicitudRegistroUsuarioDTO solicitud);

    RespuestaAutenticacionDTO iniciarSesion(SolicitudInicioSesionDTO solicitud);

    Usuario obtenerPerfilPorDni(String dni);
}
