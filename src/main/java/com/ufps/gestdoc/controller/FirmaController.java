package com.ufps.gestdoc.controller;

import com.ufps.gestdoc.dto.ApiResponse;
import com.ufps.gestdoc.model.Firma;
import com.ufps.gestdoc.service.FirmaService;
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
@RequestMapping("/api/firmas")
@AllArgsConstructor
@Slf4j
public class FirmaController {

    private FirmaService firmaService;

    @PostMapping("/crear/{documentoId}/{usuarioId}")
    @PreAuthorize("hasRole('VERIFICADOR') or hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Firma>> crearFirma(
            @PathVariable Long documentoId,
            @PathVariable Long usuarioId) {
        Firma firma = firmaService.crearFirmaParaDocumento(documentoId, usuarioId);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Firma creada", firma),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/token/{token}")
    public ResponseEntity<ApiResponse<Firma>> obtenerFirmaByToken(@PathVariable String token) {
        Firma firma = firmaService.obtenerFirmaByToken(token);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Firma obtenida", firma),
                HttpStatus.OK
        );
    }

    @PostMapping("/{token}/firmar")
    public ResponseEntity<ApiResponse<Firma>> firmarDocumento(
            @PathVariable String token,
            @RequestParam String razonFirma,
            @RequestParam(required = false) String datosFirma) {
        Firma firma = firmaService.firmarDocumento(token, razonFirma, datosFirma);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Documento firmado", firma),
                HttpStatus.OK
        );
    }

    @PostMapping("/{token}/rechazar")
    public ResponseEntity<ApiResponse<Firma>> rechazarFirma(
            @PathVariable String token,
            @RequestParam String razonRechazo) {
        Firma firma = firmaService.rechazarFirma(token, razonRechazo);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Firma rechazada", firma),
                HttpStatus.OK
        );
    }

    @GetMapping("/usuario/{usuarioId}/pendientes")
    public ResponseEntity<ApiResponse<List<Firma>>> obtenerFirmasPendientes(@PathVariable Long usuarioId) {
        List<Firma> firmas = firmaService.obtenerFirmasPendientes(usuarioId);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Firmas pendientes obtenidas", firmas),
                HttpStatus.OK
        );
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponse<List<Firma>>> obtenerFirmasDelUsuario(@PathVariable Long usuarioId) {
        List<Firma> firmas = firmaService.obtenerFirmasDelUsuario(usuarioId);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Firmas del usuario obtenidas", firmas),
                HttpStatus.OK
        );
    }

    @GetMapping("/documento/{documentoId}")
    public ResponseEntity<ApiResponse<List<Firma>>> obtenerFirmasDelDocumento(@PathVariable Long documentoId) {
        List<Firma> firmas = firmaService.obtenerFirmasDelDocumento(documentoId);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Firmas del documento obtenidas", firmas),
                HttpStatus.OK
        );
    }
}
