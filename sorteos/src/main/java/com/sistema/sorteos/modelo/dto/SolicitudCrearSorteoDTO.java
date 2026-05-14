package com.sistema.sorteos.modelo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record SolicitudCrearSorteoDTO(
        @NotBlank(message = "El titulo es obligatorio")
        @Size(max = 150, message = "El titulo no debe exceder 150 caracteres")
        String titulo,

        @NotBlank(message = "La descripcion es obligatoria")
        @Size(max = 500, message = "La descripcion no debe exceder 500 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        BigDecimal precio,

        @NotBlank(message = "La foto del premio es obligatoria")
        String fotoPremioUrl,

        @NotNull(message = "La hora de realizacion es obligatoria")
        LocalTime horaRealizacion,

        @NotNull(message = "El QR Yape es obligatorio")
        Long qrYapeId,

        @NotNull(message = "La fecha del sorteo es obligatoria")
        LocalDate fechaSorteo
) {
}
