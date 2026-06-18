package com.ufps.gestdoc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;

    private String tipoToken = "Bearer";

    private Long usuarioId;

    private String email;

    private String nombre;

    private String apellido;

    private String rol;

    private Boolean requiereVerificacionDosFactores;

    private String codigoVerificacionEnviado;

    public LoginResponse(String token, Long usuarioId, String email, String nombre, String apellido, String rol) {
        this.token = token;
        this.usuarioId = usuarioId;
        this.email = email;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
    }
}
