package com.sistema.sorteos.controlador;

import com.sistema.sorteos.modelo.dto.RespuestaVerificacionPagoDTO;
import com.sistema.sorteos.servicio.PagoServicio;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/pagos")
public class AdminPagoControlador {

    private final PagoServicio pagoServicio;

    public AdminPagoControlador(PagoServicio pagoServicio) {
        this.pagoServicio = pagoServicio;
    }

    @PostMapping("/{id}/verificar")
    public RespuestaVerificacionPagoDTO verificarPago(@PathVariable("id") Long pagoId) {
        return pagoServicio.verificarPagoYGenerarTickets(pagoId);
    }
}