package com.sistema.sorteos.modelo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SolicitudCrearPagoDTO(
        @NotNull(message = "El sorteo es obligatorio")
        Long sorteoId,

        @NotNull(message = "La cantidad de tickets es obligatoria")
        @Min(value = 1, message = "La cantidad de tickets debe ser mayor a cero")
        @Max(value = 999, message = "La cantidad de tickets no puede exceder 999")
        Integer cantidadTickets
) {
}