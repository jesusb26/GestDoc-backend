package com.ufps.gestdoc.controller;

import com.ufps.gestdoc.dto.ApiResponse;
import com.ufps.gestdoc.dto.UsuarioDTO;
import com.ufps.gestdoc.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@AllArgsConstructor
public class UsuarioController {

    private UsuarioRepository usuarioRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UsuarioDTO>>> listarUsuarios() {
        List<UsuarioDTO> usuarios = usuarioRepository.findAll().stream()
                .map(UsuarioDTO::fromEntity)
                .toList();

        return new ResponseEntity<>(
                new ApiResponse<>(true, "Usuarios obtenidos", usuarios),
                HttpStatus.OK
        );
    }
}
