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
@Table(name = "flujos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Flujo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es requerido")
    @Column(nullable = false)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_creador_id", nullable = false)
    private Usuario usuarioCreador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoFlujo estado;

    @Lob
    @Column(name = "estructura_json", columnDefinition = "TEXT")
    private String estructuraJson;

    @Column(nullable = false)
    private Integer version = 1;

    @OneToMany(mappedBy = "flujo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Documento> documentos = new ArrayList<>();

    @OneToMany(mappedBy = "flujo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EstadoFlujoDocumento> estadosFlujo = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "fecha_publicacion")
    private LocalDateTime fechaPublicacion;

    @Column(nullable = false)
    private Boolean activo = true;

    public enum EstadoFlujo {
        BORRADOR,
        PUBLICADO,
        PAUSADO,
        INACTIVO
    }
}
