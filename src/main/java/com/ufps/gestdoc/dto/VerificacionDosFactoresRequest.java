package com.ufps.gestdoc.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificacionDosFactoresRequest {

    @NotBlank(message = "El email es requerido")
    private String email;

    @NotBlank(message = "El código es requerido")
    private String codigo;
}
