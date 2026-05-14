package com.sistema.sorteos.repositorio;

import com.sistema.sorteos.modelo.entidad.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepositorio extends JpaRepository<Ticket, Long> {
}