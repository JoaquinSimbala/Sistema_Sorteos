package com.sistema.sorteos.servicio;

import com.sistema.sorteos.modelo.dto.SolicitudCrearSorteoDTO;
import com.sistema.sorteos.modelo.dto.SorteoResumenDTO;
import java.util.List;

public interface SorteoServicio {

    List<SorteoResumenDTO> listarSorteosPublicos();

    SorteoResumenDTO crearSorteo(SolicitudCrearSorteoDTO solicitud);
}
