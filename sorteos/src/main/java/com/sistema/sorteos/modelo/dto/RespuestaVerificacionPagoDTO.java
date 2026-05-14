package com.sistema.sorteos.modelo.dto;

public record RespuestaVerificacionPagoDTO(
        Long pagoId,
        String estado,
        Integer ticketsGenerados
) {
}