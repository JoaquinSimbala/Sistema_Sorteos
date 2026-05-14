package com.sistema.sorteos.modelo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitudRegistroUsuarioDTO(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "^\\d{8}$", message = "El DNI debe tener 8 digitos")
        String dni,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 120, message = "Los nombres no deben exceder 120 caracteres")
        String nombres,

        @NotBlank(message = "El celular es obligatorio")
        @Size(max = 20, message = "El celular no debe exceder 20 caracteres")
        String celular,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 6, max = 60, message = "La contrasena debe tener entre 6 y 60 caracteres")
        String contrasena
) {
}
