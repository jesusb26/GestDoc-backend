package com.ufps.gestdoc.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "firmas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Firma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_id", nullable = false)
    private Documento documento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, unique = true)
    private String tokenFirma;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoFirma estado;

    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_firma")
    private LocalDateTime fechaFirma;

    @Column(columnDefinition = "TEXT")
    private String razonFirma;

    @Column(name = "datos_firma")
    private String datosFirma;

    @Column(name = "hash_documento")
    private String hashDocumento;

    @Column(name = "ip_direccion")
    private String ipDireccion;

    @Column(name = "agente_usuario")
    private String agenteUsuario;

    public enum EstadoFirma {
        PENDIENTE,
        FIRMADO,
        RECHAZADO,
        EXPIRADO,
        CANCELADO
    }
}
