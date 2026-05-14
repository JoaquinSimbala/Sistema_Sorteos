package com.sistema.sorteos.modelo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record DetalleSorteoDTO(
        Long id,
        String titulo,
        String descripcion,
        BigDecimal precio,
        String fotoPremioUrl,
        LocalDate fechaSorteo,
        LocalTime horaRealizacion,
        List<ImagenSorteoDTO> imagenes,
        MetodoSorteoDTO metodoSorteo,
        String qrYapeUrl
) {
}