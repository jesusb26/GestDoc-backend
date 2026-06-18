package com.ufps.gestdoc.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "estado_flujo_documento")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoFlujoDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flujo_id", nullable = false)
    private Flujo flujo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_id", nullable = false)
    private Documento documento;

    @Column(name = "nodo_actual", nullable = false)
    private String nodoActual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEjecucion estadoEjecucion;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaInicio;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "fecha_finalizacion")
    private LocalDateTime fechaFinalizacion;

    @Column(columnDefinition = "TEXT")
    private String comentarios;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_responsable_id")
    private Usuario usuarioResponsable;

    public enum EstadoEjecucion {
        PENDIENTE,
        EN_PROCESO,
        COMPLETADO,
        RECHAZADO,
        PAUSADO
    }
}
