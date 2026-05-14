package com.sistema.sorteos.controlador;

import com.sistema.sorteos.modelo.dto.SolicitudCrearSorteoDTO;
import com.sistema.sorteos.modelo.dto.SorteoResumenDTO;
import com.sistema.sorteos.servicio.SorteoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/sorteos")
public class AdminSorteoControlador {

    private final SorteoServicio sorteoServicio;

    public AdminSorteoControlador(SorteoServicio sorteoServicio) {
        this.sorteoServicio = sorteoServicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SorteoResumenDTO crearSorteo(@Valid @RequestBody SolicitudCrearSorteoDTO solicitud) {
        return sorteoServicio.crearSorteo(solicitud);
    }
}
