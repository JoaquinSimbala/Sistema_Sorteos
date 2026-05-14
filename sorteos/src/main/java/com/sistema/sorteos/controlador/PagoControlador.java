package com.sistema.sorteos.controlador;

import com.sistema.sorteos.modelo.dto.RespuestaPagoPendienteDTO;
import com.sistema.sorteos.modelo.dto.SolicitudCrearPagoDTO;
import com.sistema.sorteos.servicio.PagoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagos")
public class PagoControlador {

    private final PagoServicio pagoServicio;

    public PagoControlador(PagoServicio pagoServicio) {
        this.pagoServicio = pagoServicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaPagoPendienteDTO crearPago(
            @Valid @RequestBody SolicitudCrearPagoDTO solicitud,
            Authentication authentication
    ) {
        return pagoServicio.crearPagoPendiente(authentication.getName(), solicitud);
    }
}