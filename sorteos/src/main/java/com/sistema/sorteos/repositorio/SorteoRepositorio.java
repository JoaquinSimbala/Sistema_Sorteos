package com.sistema.sorteos.repositorio;

import com.sistema.sorteos.modelo.entidad.Sorteo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SorteoRepositorio extends JpaRepository<Sorteo, Long> {

    List<Sorteo> findByActivoTrueOrderByFechaCreacionDesc();
}
