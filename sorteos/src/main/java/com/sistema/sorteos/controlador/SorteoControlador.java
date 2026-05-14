package com.sistema.sorteos.controlador;

import com.sistema.sorteos.modelo.dto.SorteoResumenDTO;
import com.sistema.sorteos.modelo.dto.DetalleSorteoDTO;
import com.sistema.sorteos.servicio.SorteoServicio;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sorteos")
public class SorteoControlador {

    private final SorteoServicio sorteoServicio;

    public SorteoControlador(SorteoServicio sorteoServicio) {
        this.sorteoServicio = sorteoServicio;
    }

    @GetMapping
    public List<SorteoResumenDTO> listarSorteosPublicos() {
        return sorteoServicio.listarSorteosPublicos();
    }

    @GetMapping("/{id}/detalle")
    public DetalleSorteoDTO obtenerDetalleSorteo(@PathVariable Long id) {
        return sorteoServicio.obtenerDetalleSorteoPorId(id);
    }
}
