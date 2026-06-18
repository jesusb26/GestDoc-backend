package com.ufps.gestdoc.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es requerido")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El apellido es requerido")
    @Column(nullable = false)
    private String apellido;

    @NotBlank(message = "El email es requerido")
    @Email(message = "Email debe ser válido")
    @Column(nullable = false, unique = true)
    private String email;

    @Column(unique = true)
    private String documento;

    @NotBlank(message = "La contraseña es requerida")
    @Column(nullable = false)
    private String password;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "departamento")
    private String departamento;

    @Column(name = "cargo")
    private String cargo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(nullable = false)
    private Boolean verificadoPorDosFactores = false;

    @Column(name = "codigo_dos_factores")
    private String codigoDosFactores;

    @Column(name = "fecha_expiracion_dos_factores")
    private LocalDateTime fechaExpiracionDosFactores;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    @Lob
    @Column(name = "firma_digital")
    private byte[] firmaDigital;

    @Column(name = "hash_firma")
    private String hashFirma;

    public enum Rol {
        ADMINISTRADOR,
        VERIFICADOR,
        RECEPCIONISTA
    }
}
