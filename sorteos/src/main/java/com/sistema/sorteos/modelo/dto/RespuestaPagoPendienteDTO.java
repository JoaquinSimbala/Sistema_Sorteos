package com.sistema.sorteos.modelo.dto;

import java.math.BigDecimal;

public record RespuestaPagoPendienteDTO(
        Long pagoId,
        String estado,
        Integer cantidadTickets,
        BigDecimal montoTotal,
        String qrYapeUrl,
        String mensaje
) {
}