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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "sorteos")
public class Sorteo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "foto_premio_url", nullable = false, length = 300)
    private String fotoPremioUrl;

    @Column(name = "fecha_sorteo")
    private LocalDate fechaSorteo;

    @Column(name = "hora_realizacion", nullable = false)
    private LocalTime horaRealizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_yape_id", nullable = false)
    private QrYape qrYape;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metodo_sorteo_id", nullable = false)
    private MetodoSorteo metodoSorteo;

    @Column(nullable = false)
    private Boolean activo;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    private void asignarValoresIniciales() {
        if (activo == null) {
            activo = true;
        }
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}
