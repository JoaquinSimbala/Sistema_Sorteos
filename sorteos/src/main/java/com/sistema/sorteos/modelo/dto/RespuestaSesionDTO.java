package com.sistema.sorteos.modelo.dto;

public record RespuestaSesionDTO(
        Long usuarioId,
        String nombres,
        String rol
) {
}