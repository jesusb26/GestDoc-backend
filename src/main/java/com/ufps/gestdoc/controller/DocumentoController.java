package com.ufps.gestdoc.controller;

import com.ufps.gestdoc.dto.ApiResponse;
import com.ufps.gestdoc.model.Documento;
import com.ufps.gestdoc.model.HistorialDocumento;
import com.ufps.gestdoc.service.DocumentoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/documentos")
@AllArgsConstructor
@Slf4j
public class DocumentoController {

    private DocumentoService documentoService;

    @PostMapping("/crear")
    @PreAuthorize("hasRole('RECEPCIONISTA') or hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Documento>> crearDocumento(
            @RequestParam String titulo,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) MultipartFile archivo) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            byte[] contenido = archivo != null ? archivo.getBytes() : null;
            String nombreArchivo = archivo != null ? archivo.getOriginalFilename() : "sin_archivo";
            String tipoContenido = archivo != null ? archivo.getContentType() : "text/plain";

            Documento documento = documentoService.crearDocumento(
                    email, titulo, descripcion, nombreArchivo, contenido, tipoContenido
            );

            return new ResponseEntity<>(
                    new ApiResponse<>(true, "Documento creado exitosamente", documento),
                    HttpStatus.CREATED
            );
        } catch (IOException e) {
            log.error("Error al procesar archivo", e);
            return new ResponseEntity<>(
                    new ApiResponse<>(false, "Error al procesar el archivo"),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Documento>> obtenerDocumento(@PathVariable Long id) {
        Documento documento = documentoService.obtenerDocumento(id);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Documento obtenido", documento),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}/descargar")
    public ResponseEntity<byte[]> descargarDocumento(@PathVariable Long id) {
        Documento documento = documentoService.obtenerDocumento(id);
        byte[] contenido = documento.getContenido() != null ? documento.getContenido() : new byte[0];
        String nombreArchivo = documento.getNombreArchivo() != null ? documento.getNombreArchivo() : "documento-" + id;
        String tipoContenido = documento.getTipoContenido() != null ? documento.getTipoContenido() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(tipoContenido));
        headers.setContentLength(contenido.length);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(nombreArchivo, StandardCharsets.UTF_8)
                .build());

        return new ResponseEntity<>(contenido, headers, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Documento>>> obtenerMisDocumentos(
            @RequestParam(required = false) String estado) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            Documento.EstadoDocumento estadoDocumento = estado != null && !estado.isBlank()
                    ? Documento.EstadoDocumento.valueOf(estado.toUpperCase())
                    : null;
            List<Documento> documentos = documentoService.obtenerDocumentosDelUsuario(email, estadoDocumento);
            return new ResponseEntity<>(
                    new ApiResponse<>(true, "Documentos obtenidos", documentos),
                    HttpStatus.OK
            );
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(
                    new ApiResponse<>(false, "Estado invalido"),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    @PutMapping("/{id}/editar")
    @PreAuthorize("hasRole('RECEPCIONISTA') or hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<Documento>> editarDocumento(
            @PathVariable Long id,
            @RequestParam String titulo,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) MultipartFile archivo) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            byte[] contenido = archivo != null ? archivo.getBytes() : null;

            Documento documento = documentoService.editarDocumento(
                    id, titulo, descripcion, contenido, email
            );

            return new ResponseEntity<>(
                    new ApiResponse<>(true, "Documento actualizado", documento),
                    HttpStatus.OK
            );
        } catch (IOException e) {
            log.error("Error al procesar archivo", e);
            return new ResponseEntity<>(
                    new ApiResponse<>(false, "Error al procesar el archivo"),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    @PutMapping("/{id}/cambiar-estado")
    public ResponseEntity<ApiResponse<String>> cambiarEstado(
            @PathVariable Long id,
            @RequestParam String estado) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            Documento.EstadoDocumento nuevoEstado = Documento.EstadoDocumento.valueOf(estado.toUpperCase());
            documentoService.cambiarEstadoDocumento(id, nuevoEstado, email);

            return new ResponseEntity<>(
                    new ApiResponse<>(true, "Estado del documento cambiado", "OK"),
                    HttpStatus.OK
            );
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(
                    new ApiResponse<>(false, "Estado invalido"),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    @PostMapping("/{id}/compartir/{usuarioId}")
    public ResponseEntity<ApiResponse<String>> compartirDocumento(
            @PathVariable Long id,
            @PathVariable Long usuarioId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        documentoService.compartirDocumento(id, usuarioId, email);

        return new ResponseEntity<>(
                new ApiResponse<>(true, "Documento compartido", "OK"),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<ApiResponse<List<HistorialDocumento>>> obtenerHistorial(@PathVariable Long id) {
        List<HistorialDocumento> historial = documentoService.obtenerHistorialDocumento(id);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "Historial obtenido", historial),
                HttpStatus.OK
        );
    }
}
