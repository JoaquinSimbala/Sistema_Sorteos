package com.sistema.sorteos.modelo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SolicitudInicioSesionDTO(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "^\\d{8}$", message = "El DNI debe tener 8 digitos")
        String dni,

        @NotBlank(message = "La contrasena es obligatoria")
        String contrasena
) {
}
