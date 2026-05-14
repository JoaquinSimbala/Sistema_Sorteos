package com.sistema.sorteos.repositorio;

import com.sistema.sorteos.modelo.entidad.MetodoSorteo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetodoSorteoRepositorio extends JpaRepository<MetodoSorteo, Long> {

	java.util.Optional<MetodoSorteo> findFirstByOrderByIdAsc();
}