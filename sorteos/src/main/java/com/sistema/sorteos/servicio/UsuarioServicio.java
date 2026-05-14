package com.sistema.sorteos.servicio;

import com.sistema.sorteos.modelo.dto.SolicitudInicioSesionDTO;
import com.sistema.sorteos.modelo.dto.SolicitudRegistroUsuarioDTO;
import com.sistema.sorteos.modelo.entidad.Usuario;

public interface UsuarioServicio {

    Usuario registrarUsuario(SolicitudRegistroUsuarioDTO solicitud);

    Usuario iniciarSesion(SolicitudInicioSesionDTO solicitud);

    Usuario obtenerPerfilPorDni(String dni);
}
