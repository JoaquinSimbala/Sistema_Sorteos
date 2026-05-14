package com.sistema.sorteos.repositorio;

import com.sistema.sorteos.modelo.entidad.ImagenSorteo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImagenSorteoRepositorio extends JpaRepository<ImagenSorteo, Long> {

    List<ImagenSorteo> findBySorteoIdOrderByOrdenAsc(Long sorteoId);
}