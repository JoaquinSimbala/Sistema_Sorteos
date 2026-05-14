package com.sistema.sorteos.modelo.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tokens_refresco_usuario")
public class TokenRefrescoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, unique = true, length = 64)
    private String hashToken;

    @Column(nullable = false)
    private Instant expiracion;

    @Column(nullable = false)
    private Boolean revocado;

    @Column(nullable = false, updatable = false)
    private Instant creadoEn;

    private Instant revocadoEn;

    @PrePersist
    void aplicarValoresIniciales() {
        if (creadoEn == null) {
            creadoEn = Instant.now();
        }
        if (revocado == null) {
            revocado = false;
        }
    }
}