package com.sistema.sorteos.servicio.impl;

import com.sistema.sorteos.modelo.dto.SolicitudCrearSorteoDTO;
import com.sistema.sorteos.modelo.dto.SorteoResumenDTO;
import com.sistema.sorteos.modelo.entidad.Sorteo;
import com.sistema.sorteos.repositorio.SorteoRepositorio;
import com.sistema.sorteos.servicio.SorteoServicio;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SorteoServicioImpl implements SorteoServicio {

    private final SorteoRepositorio sorteoRepositorio;

    public SorteoServicioImpl(SorteoRepositorio sorteoRepositorio) {
        this.sorteoRepositorio = sorteoRepositorio;
    }

    @Override
    public List<SorteoResumenDTO> listarSorteosPublicos() {
        return sorteoRepositorio.findByActivoTrueOrderByFechaCreacionDesc()
                .stream()
                .map(this::convertirResumen)
                .toList();
    }

    @Override
    public SorteoResumenDTO crearSorteo(SolicitudCrearSorteoDTO solicitud) {
        Sorteo sorteo = new Sorteo();
        sorteo.setTitulo(solicitud.titulo());
        sorteo.setDescripcion(solicitud.descripcion());
        sorteo.setPrecio(solicitud.precio());
        sorteo.setFotoPremioUrl(solicitud.fotoPremioUrl());
        sorteo.setQrAdminUrl(solicitud.qrAdminUrl());
        sorteo.setFechaSorteo(solicitud.fechaSorteo());
        sorteo.setActivo(true);

        Sorteo guardado = sorteoRepositorio.save(sorteo);
        return convertirResumen(guardado);
    }

    private SorteoResumenDTO convertirResumen(Sorteo sorteo) {
        return new SorteoResumenDTO(
                sorteo.getId(),
                sorteo.getTitulo(),
                sorteo.getDescripcion(),
                sorteo.getPrecio(),
                sorteo.getFotoPremioUrl(),
                sorteo.getFechaSorteo()
        );
    }
}
