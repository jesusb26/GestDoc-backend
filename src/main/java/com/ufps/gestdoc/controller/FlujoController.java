package com.ufps.gestdoc.controller;

import com.ufps.gestdoc.dto.ApiResponse;
import com.ufps.gestdoc.model.Flujo;
import com.ufps.gestdoc.service.FlujoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flujos")
@AllArgsConstructor
@Slf4j
public class FlujoController {

    private FlujoService flujoService;

    @PostMapping("/crear")
    @PreAuthorize("hasRole('RECEPCIONISTA') or hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Flujo>> crearFlujo(
            @RequestParam String nombre,
            @RequestParam(required = false) String descripcion) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Flujo flujo = flujoService.crearFlujo(nombre, descripcion, email);

        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujo creado exitosamente", flujo),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Flujo>> obtenerFlujo(@PathVariable Long id) {
        Flujo flujo = flujoService.obtenerFlujo(id);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujo obtenido", flujo),
                HttpStatus.OK
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Flujo>>> obtenerMisFlujos() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        List<Flujo> flujos = flujoService.obtenerFlujosDelUsuario(email);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujos obtenidos", flujos),
                HttpStatus.OK
        );
    }

    @GetMapping("/publicados")
    public ResponseEntity<ApiResponse<List<Flujo>>> obtenerFlujosPublicados() {
        List<Flujo> flujos = flujoService.obtenerFlujosPublicados();
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujos publicados obtenidos", flujos),
                HttpStatus.OK
        );
    }

    @PutMapping("/{id}/actualizar")
    public ResponseEntity<ApiResponse<Flujo>> actualizarFlujo(
            @PathVariable Long id,
            @RequestParam String nombre,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) String estructuraJson) {
        Flujo flujo = flujoService.actualizarFlujo(id, nombre, descripcion, estructuraJson);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujo actualizado", flujo),
                HttpStatus.OK
        );
    }

    @PostMapping("/{id}/publicar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Flujo>> publicarFlujo(@PathVariable Long id) {
        Flujo flujo = flujoService.publicarFlujo(id);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujo publicado", flujo),
                HttpStatus.OK
        );
    }

    @PostMapping("/{id}/pausar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Flujo>> pausarFlujo(@PathVariable Long id) {
        Flujo flujo = flujoService.pausarFlujo(id);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujo pausado", flujo),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<String>> eliminarFlujo(@PathVariable Long id) {
        flujoService.eliminarFlujo(id);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Flujo desactivado", "OK"),
                HttpStatus.OK
        );
    }
}
