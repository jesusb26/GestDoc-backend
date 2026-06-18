package com.ufps.gestdoc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private Boolean exito;

    private String mensaje;

    private T datos;

    private Integer codigo;

    public ApiResponse(Boolean exito, String mensaje) {
        this.exito = exito;
        this.mensaje = mensaje;
    }

    public ApiResponse(Boolean exito, String mensaje, T datos) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.datos = datos;
    }
}
