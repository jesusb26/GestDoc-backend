package com.ufps.gestdoc.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documentos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es requerido")
    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private String nombreArchivo;

    @Lob
    @Column(name = "contenido")
    private byte[] contenido;

    @Column(name = "tipo_contenido")
    private String tipoContenido;

    @Column(name = "tamano_bytes")
    private Long tamanioBytes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_creador_id", nullable = false)
    private Usuario usuarioCreador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDocumento estado;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(name = "numero_versiones_totales")
    private Integer numeroVersionesTotales = 1;

    @OneToMany(mappedBy = "documento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HistorialDocumento> historial = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "documento_usuarios_compartido",
            joinColumns = @JoinColumn(name = "documento_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private List<Usuario> usuariosCompartido = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flujo_id")
    private Flujo flujo;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "fecha_publicacion")
    private LocalDateTime fechaPublicacion;

    @Column(name = "comentarios")
    private String comentarios;

    public enum EstadoDocumento {
        BORRADOR,
        EN_REVISION,
        PENDIENTE_VERIFICACION,
        VERIFICADO,
        PUBLICADO,
        RECHAZADO,
        ARCHIVADO
    }
}
