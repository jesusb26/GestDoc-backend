package com.ufps.gestdoc.dto;

import com.ufps.gestdoc.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {

    private Long id;

    private String nombre;

    private String apellido;

    private String email;

    private String documento;

    private String telefono;

    private String departamento;

    private String cargo;

    private String rol;

    private Boolean activo;

    private Boolean verificadoPorDosFactores;

    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaActualizacion;

    private LocalDateTime ultimoAcceso;

    private String hashFirma;

    public static UsuarioDTO fromEntity(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setEmail(usuario.getEmail());
        dto.setDocumento(usuario.getDocumento());
        dto.setTelefono(usuario.getTelefono());
        dto.setDepartamento(usuario.getDepartamento());
        dto.setCargo(usuario.getCargo());
        dto.setRol(usuario.getRol().toString());
        dto.setActivo(usuario.getActivo());
        dto.setVerificadoPorDosFactores(usuario.getVerificadoPorDosFactores());
        dto.setFechaCreacion(usuario.getFechaCreacion());
        dto.setFechaActualizacion(usuario.getFechaActualizacion());
        dto.setUltimoAcceso(usuario.getUltimoAcceso());
        dto.setHashFirma(usuario.getHashFirma());
        return dto;
    }
}
