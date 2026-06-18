package com.ufps.gestdoc.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistroRequest {

    @NotBlank(message = "El nombre es requerido")
    private String nombre;

    @NotBlank(message = "El apellido es requerido")
    private String apellido;

    @NotBlank(message = "El email es requerido")
    @Email(message = "El email debe ser válido")
    private String email;

    private String documento;

    @NotBlank(message = "La contraseña es requerida")
    private String password;

    @NotBlank(message = "La confirmación de contraseña es requerida")
    private String passwordConfirm;

    private String telefono;

    private String departamento;

    private String cargo;
}
