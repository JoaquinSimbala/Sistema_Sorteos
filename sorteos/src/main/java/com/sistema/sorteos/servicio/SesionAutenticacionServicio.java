package com.sistema.sorteos.servicio;

import com.sistema.sorteos.modelo.dto.RespuestaSesionDTO;
import com.sistema.sorteos.modelo.entidad.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface SesionAutenticacionServicio {

    RespuestaSesionDTO crearSesion(Usuario usuario, HttpServletResponse response);

    RespuestaSesionDTO renovarSesion(HttpServletRequest request, HttpServletResponse response);

    void cerrarSesion(HttpServletRequest request, HttpServletResponse response);
}