package com.sistema.sorteos.repositorio;

import com.sistema.sorteos.modelo.entidad.Pago;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepositorio extends JpaRepository<Pago, Long> {

    Optional<Pago> findByIdAndUsuarioDni(Long id, String dni);
}