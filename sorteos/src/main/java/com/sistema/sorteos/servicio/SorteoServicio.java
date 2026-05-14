package com.sistema.sorteos.servicio;

import com.sistema.sorteos.modelo.dto.SolicitudCrearSorteoDTO;
import com.sistema.sorteos.modelo.dto.DetalleSorteoDTO;
import com.sistema.sorteos.modelo.dto.SorteoResumenDTO;
import java.util.List;

public interface SorteoServicio {

    List<SorteoResumenDTO> listarSorteosPublicos();

    DetalleSorteoDTO obtenerDetalleSorteoPorId(Long sorteoId);

    SorteoResumenDTO crearSorteo(SolicitudCrearSorteoDTO solicitud);
}
