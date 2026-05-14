package com.sistema.sorteos.modelo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SorteoResumenDTO(
        Long id,
        String titulo,
        String descripcion,
        BigDecimal precio,
        String fotoPremioUrl,
        LocalDate fechaSorteo
) {
}
