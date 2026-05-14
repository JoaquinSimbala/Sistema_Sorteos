package com.sistema.sorteos.modelo.dto;

public record RespuestaAutenticacionDTO(
        String token,
        String tipoToken,
        Long usuarioId,
        String nombres,
        String rol
) {
}
