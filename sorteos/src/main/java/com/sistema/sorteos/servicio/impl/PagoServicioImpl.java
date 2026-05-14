package com.sistema.sorteos.servicio.impl;

import com.sistema.sorteos.modelo.dto.RespuestaPagoPendienteDTO;
import com.sistema.sorteos.modelo.dto.RespuestaVerificacionPagoDTO;
import com.sistema.sorteos.modelo.dto.SolicitudCrearPagoDTO;
import com.sistema.sorteos.modelo.entidad.EstadoPago;
import com.sistema.sorteos.modelo.entidad.Pago;
import com.sistema.sorteos.modelo.entidad.Sorteo;
import com.sistema.sorteos.modelo.entidad.Ticket;
import com.sistema.sorteos.modelo.entidad.Usuario;
import com.sistema.sorteos.repositorio.PagoRepositorio;
import com.sistema.sorteos.repositorio.SorteoRepositorio;
import com.sistema.sorteos.repositorio.TicketRepositorio;
import com.sistema.sorteos.repositorio.UsuarioRepositorio;
import com.sistema.sorteos.servicio.PagoServicio;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PagoServicioImpl implements PagoServicio {

    private final PagoRepositorio pagoRepositorio;
    private final TicketRepositorio ticketRepositorio;
    private final SorteoRepositorio sorteoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public PagoServicioImpl(
            PagoRepositorio pagoRepositorio,
            TicketRepositorio ticketRepositorio,
            SorteoRepositorio sorteoRepositorio,
            UsuarioRepositorio usuarioRepositorio
    ) {
        this.pagoRepositorio = pagoRepositorio;
        this.ticketRepositorio = ticketRepositorio;
        this.sorteoRepositorio = sorteoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public RespuestaPagoPendienteDTO crearPagoPendiente(String dniUsuario, SolicitudCrearPagoDTO solicitud) {
        if (solicitud.cantidadTickets() == null || solicitud.cantidadTickets() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad de tickets debe ser un entero mayor a cero");
        }

        Usuario usuario = usuarioRepositorio.findByDni(dniUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Sorteo sorteo = sorteoRepositorio.findById(solicitud.sorteoId())
                .filter(Sorteo::getActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sorteo no encontrado"));

        BigDecimal montoTotal = sorteo.getPrecio().multiply(BigDecimal.valueOf(solicitud.cantidadTickets()));

        Pago pago = new Pago();
        pago.setUsuario(usuario);
        pago.setSorteo(sorteo);
        pago.setCantidadTickets(solicitud.cantidadTickets());
        pago.setMontoTotal(montoTotal);
        pago.setEstado(EstadoPago.PENDIENTE);

        Pago guardado = pagoRepositorio.save(pago);

        return new RespuestaPagoPendienteDTO(
                guardado.getId(),
                guardado.getEstado().name(),
                guardado.getCantidadTickets(),
                guardado.getMontoTotal(),
                sorteo.getQrYape().getUrlQr(),
                "Pago registrado como pendiente. Cuando el admin verifique el comprobante se generaran los tickets."
        );
    }

    @Override
    public RespuestaVerificacionPagoDTO verificarPagoYGenerarTickets(Long pagoId) {
        Pago pago = pagoRepositorio.findById(pagoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pago no encontrado"));

        if (pago.getEstado() == EstadoPago.VERIFICADO) {
            return new RespuestaVerificacionPagoDTO(pago.getId(), pago.getEstado().name(), 0);
        }

        if (pago.getEstado() == EstadoPago.RECHAZADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden generar tickets para un pago rechazado");
        }

        pago.setEstado(EstadoPago.VERIFICADO);
        pago.setFechaVerificacion(LocalDateTime.now());
        pagoRepositorio.save(pago);

        List<Ticket> tickets = new ArrayList<>();
        for (int i = 0; i < pago.getCantidadTickets(); i++) {
            Ticket ticket = new Ticket();
            ticket.setPago(pago);
            ticket.setUsuario(pago.getUsuario());
            ticket.setSorteo(pago.getSorteo());
            ticket.setCodigoTicket(generarCodigoTicket(pago.getSorteo().getId(), pago.getUsuario().getId()));
            tickets.add(ticket);
        }

        ticketRepositorio.saveAll(tickets);

        return new RespuestaVerificacionPagoDTO(pago.getId(), pago.getEstado().name(), tickets.size());
    }

    private String generarCodigoTicket(Long sorteoId, Long usuarioId) {
        String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        return "TK-" + sorteoId + "-" + usuarioId + "-" + sufijo;
    }
}