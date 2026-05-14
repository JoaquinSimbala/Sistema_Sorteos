package com.sistema.sorteos.repositorio;

import com.sistema.sorteos.modelo.entidad.TokenRefrescoUsuario;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenRefrescoUsuarioRepositorio extends JpaRepository<TokenRefrescoUsuario, Long> {

    Optional<TokenRefrescoUsuario> findByHashTokenAndRevocadoFalseAndExpiracionAfter(String hashToken, Instant fechaActual);

    Optional<TokenRefrescoUsuario> findByHashToken(String hashToken);
}