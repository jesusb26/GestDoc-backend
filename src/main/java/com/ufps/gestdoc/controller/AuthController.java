package com.ufps.gestdoc.controller;

import com.ufps.gestdoc.dto.ApiResponse;
import com.ufps.gestdoc.dto.LoginRequest;
import com.ufps.gestdoc.dto.LoginResponse;
import com.ufps.gestdoc.dto.RegistroRequest;
import com.ufps.gestdoc.dto.UsuarioDTO;
import com.ufps.gestdoc.dto.VerificacionDosFactoresRequest;
import com.ufps.gestdoc.service.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
@Slf4j
public class AuthController {

    private AuthService authService;

    @PostMapping("/registro")
    public ResponseEntity<ApiResponse<UsuarioDTO>> registro(@Valid @RequestBody RegistroRequest registroRequest) {
        log.info("Nuevo registro solicitado para: {}", registroRequest.getEmail());
        UsuarioDTO usuarioDTO = authService.registro(registroRequest);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Usuario registrado exitosamente", usuarioDTO),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login solicitado para: {}", loginRequest.getEmail());
        LoginResponse loginResponse = authService.login(loginRequest);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Login exitoso. Verificación en dos factores requerida", loginResponse),
                HttpStatus.OK
        );
    }

    @PostMapping("/verificar-dos-factores")
    public ResponseEntity<ApiResponse<LoginResponse>> verificarDosFactores(
            @Valid @RequestBody VerificacionDosFactoresRequest request) {
        log.info("Verificación de dos factores para: {}", request.getEmail());
        LoginResponse loginResponse = authService.verificarCodigoDosFactores(request.getEmail(), request.getCodigo());
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Verificación exitosa", loginResponse),
                HttpStatus.OK
        );
    }

    @GetMapping("/perfil")
    public ResponseEntity<ApiResponse<UsuarioDTO>> obtenerPerfil() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        log.info("Obteniendo perfil para: {}", email);
        UsuarioDTO usuarioDTO = authService.obtenerPerfil(email);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Perfil obtenido", usuarioDTO),
                HttpStatus.OK
        );
    }

    @PutMapping("/perfil")
    public ResponseEntity<ApiResponse<UsuarioDTO>> actualizarPerfil(
            @Valid @RequestBody UsuarioDTO usuarioDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        log.info("Actualizando perfil para: {}", email);
        UsuarioDTO usuarioActualizado = authService.actualizarPerfil(email, usuarioDTO);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Perfil actualizado", usuarioActualizado),
                HttpStatus.OK
        );
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Servidor funcionando correctamente", "OK"),
                HttpStatus.OK
        );
    }
}
