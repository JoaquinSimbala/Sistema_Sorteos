package com.sistema.sorteos.servicio;

import com.sistema.sorteos.modelo.dto.RespuestaPagoPendienteDTO;
import com.sistema.sorteos.modelo.dto.RespuestaVerificacionPagoDTO;
import com.sistema.sorteos.modelo.dto.SolicitudCrearPagoDTO;

public interface PagoServicio {

    RespuestaPagoPendienteDTO crearPagoPendiente(String dniUsuario, SolicitudCrearPagoDTO solicitud);

    RespuestaVerificacionPagoDTO verificarPagoYGenerarTickets(Long pagoId);
}