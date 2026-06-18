package com.ufps.gestdoc.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_documentos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_id", nullable = false)
    private Documento documento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOperacion tipoOperacion;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "version_anterior")
    private Integer versionAnterior;

    @Column(name = "version_nueva")
    private Integer versionNueva;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaOperacion;

    @Column(name = "ip_direccion")
    private String ipDireccion;

    @Column(name = "cambios_json", columnDefinition = "TEXT")
    private String cambiosJson;

    public enum TipoOperacion {
        CREACION,
        EDICION,
        DESCARGA,
        COMPARTICION,
        CAMBIO_ESTADO,
        VERSIONAMIENTO,
        ELIMINACION_LOGICA,
        PUBLICACION
    }
}
