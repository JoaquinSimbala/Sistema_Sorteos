package com.sistema.sorteos.servicio.impl;

import com.sistema.sorteos.modelo.dto.SolicitudCrearSorteoDTO;
import com.sistema.sorteos.modelo.dto.DetalleSorteoDTO;
import com.sistema.sorteos.modelo.dto.ImagenSorteoDTO;
import com.sistema.sorteos.modelo.dto.MetodoSorteoDTO;
import com.sistema.sorteos.modelo.dto.SorteoResumenDTO;
import com.sistema.sorteos.modelo.entidad.ImagenSorteo;
import com.sistema.sorteos.modelo.entidad.MetodoSorteo;
import com.sistema.sorteos.modelo.entidad.QrYape;
import com.sistema.sorteos.modelo.entidad.Sorteo;
import com.sistema.sorteos.repositorio.ImagenSorteoRepositorio;
import com.sistema.sorteos.repositorio.MetodoSorteoRepositorio;
import com.sistema.sorteos.repositorio.QrYapeRepositorio;
import com.sistema.sorteos.repositorio.SorteoRepositorio;
import com.sistema.sorteos.servicio.SorteoServicio;
import java.util.List;
import java.time.LocalTime;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class SorteoServicioImpl implements SorteoServicio {

    private final SorteoRepositorio sorteoRepositorio;
    private final QrYapeRepositorio qrYapeRepositorio;
    private final ImagenSorteoRepositorio imagenSorteoRepositorio;
    private final MetodoSorteoRepositorio metodoSorteoRepositorio;

    public SorteoServicioImpl(
            SorteoRepositorio sorteoRepositorio,
            QrYapeRepositorio qrYapeRepositorio,
            ImagenSorteoRepositorio imagenSorteoRepositorio,
            MetodoSorteoRepositorio metodoSorteoRepositorio
    ) {
        this.sorteoRepositorio = sorteoRepositorio;
        this.qrYapeRepositorio = qrYapeRepositorio;
        this.imagenSorteoRepositorio = imagenSorteoRepositorio;
        this.metodoSorteoRepositorio = metodoSorteoRepositorio;
    }

    @Override
    public List<SorteoResumenDTO> listarSorteosPublicos() {
        return sorteoRepositorio.findByActivoTrueOrderByFechaCreacionDesc()
                .stream()
                .map(this::convertirResumen)
                .toList();
    }

        @Override
        @Transactional(readOnly = true)
        public DetalleSorteoDTO obtenerDetalleSorteoPorId(Long sorteoId) {
        Sorteo sorteo = sorteoRepositorio.findById(sorteoId)
            .filter(Sorteo::getActivo)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sorteo no encontrado"));

        List<ImagenSorteoDTO> imagenes = imagenSorteoRepositorio.findBySorteoIdOrderByOrdenAsc(sorteoId)
            .stream()
            .map(imagen -> new ImagenSorteoDTO(imagen.getId(), imagen.getUrlImagen(), imagen.getOrden()))
            .toList();

        MetodoSorteo metodo = sorteo.getMetodoSorteo();
        if (metodo == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Metodo de sorteo no encontrado");
        }

        return new DetalleSorteoDTO(
            sorteo.getId(),
            sorteo.getTitulo(),
            sorteo.getDescripcion(),
            sorteo.getPrecio(),
            sorteo.getFotoPremioUrl(),
            sorteo.getFechaSorteo(),
            sorteo.getHoraRealizacion(),
            imagenes,
            new MetodoSorteoDTO(metodo.getId(), metodo.getDescripcionMetodo()),
            sorteo.getQrYape().getUrlQr()
        );
        }

    @Override
    public SorteoResumenDTO crearSorteo(SolicitudCrearSorteoDTO solicitud) {
        MetodoSorteo metodoComun = obtenerOMCrearMetodoComun();
        QrYape qrYape = qrYapeRepositorio.findById(solicitud.qrYapeId())
            .filter(QrYape::getActivo)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El QR Yape seleccionado no existe o esta inactivo"));

        Sorteo sorteo = new Sorteo();
        sorteo.setTitulo(solicitud.titulo());
        sorteo.setDescripcion(solicitud.descripcion());
        sorteo.setPrecio(solicitud.precio());
        sorteo.setFotoPremioUrl(solicitud.fotoPremioUrl());
        sorteo.setQrYape(qrYape);
        sorteo.setHoraRealizacion(solicitud.horaRealizacion());
        sorteo.setMetodoSorteo(metodoComun);
        sorteo.setFechaSorteo(solicitud.fechaSorteo());
        sorteo.setActivo(true);

        Sorteo guardado = sorteoRepositorio.save(sorteo);

        ImagenSorteo imagenInicial = new ImagenSorteo();
        imagenInicial.setSorteo(guardado);
        imagenInicial.setUrlImagen(guardado.getFotoPremioUrl());
        imagenInicial.setOrden(1);
        imagenSorteoRepositorio.save(imagenInicial);

        return convertirResumen(guardado);
    }

    private MetodoSorteo obtenerOMCrearMetodoComun() {
        return metodoSorteoRepositorio.findFirstByOrderByIdAsc()
                .orElseGet(() -> {
                    MetodoSorteo metodo = new MetodoSorteo();
                    metodo.setDescripcionMetodo("Transmisión en vivo por TikTok. Se anunciará el ganador en directo y se mostrará el proceso completo del sorteo.");
                    return metodoSorteoRepositorio.save(metodo);
                });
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
