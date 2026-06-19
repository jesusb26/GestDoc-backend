package com.ufps.gestdoc.service;

import com.ufps.gestdoc.exception.ResourceNotFoundException;
import com.ufps.gestdoc.model.Documento;
import com.ufps.gestdoc.model.HistorialDocumento;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.DocumentoRepository;
import com.ufps.gestdoc.repository.HistorialDocumentoRepository;
import com.ufps.gestdoc.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class DocumentoService {

    private DocumentoRepository documentoRepository;
    private HistorialDocumentoRepository historialDocumentoRepository;
    private UsuarioRepository usuarioRepository;

    public Documento crearDocumento(String emailUsuario, String titulo, String descripcion,
                                    String nombreArchivo, byte[] contenido, String tipoContenido) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Documento documento = new Documento();
        documento.setTitulo(titulo);
        documento.setDescripcion(descripcion);
        documento.setNombreArchivo(nombreArchivo);
        documento.setContenido(contenido);
        documento.setTipoContenido(tipoContenido);
        documento.setTamanioBytes((long) (contenido != null ? contenido.length : 0));
        documento.setUsuarioCreador(usuario);
        documento.setEstado(Documento.EstadoDocumento.BORRADOR);
        documento.setVersion(1);
        documento.setNumeroVersionesTotales(1);

        Documento documentoGuardado = documentoRepository.save(documento);
        log.info("Documento creado: {} por usuario: {}", titulo, emailUsuario);

        registrarHistorial(documentoGuardado, usuario, HistorialDocumento.TipoOperacion.CREACION,
                "Documento creado");

        return documentoGuardado;
    }

    public Documento obtenerDocumento(Long documentoId) {
        return documentoRepository.findById(documentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento no encontrado"));
    }

    public List<Documento> obtenerDocumentosDelUsuario(String emailUsuario) {
        return obtenerDocumentosDelUsuario(emailUsuario, null);
    }

    public List<Documento> obtenerDocumentosDelUsuario(String emailUsuario, Documento.EstadoDocumento estado) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (estado != null) {
            return documentoRepository.findDocumentosDelUsuarioOCompartidosPorEstado(usuario.getId(), estado);
        }

        return documentoRepository.findDocumentosDelUsuarioOCompartidos(usuario.getId());
    }

    public Documento editarDocumento(Long documentoId, String titulo, String descripcion,
                                     byte[] contenido, String emailUsuario) {
        Documento documento = obtenerDocumento(documentoId);
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Integer versionAnterior = documento.getVersion();

        documento.setTitulo(titulo);
        documento.setDescripcion(descripcion);
        if (contenido != null) {
            documento.setContenido(contenido);
            documento.setTamanioBytes((long) contenido.length);
            documento.setVersion(documento.getVersion() + 1);
            documento.setNumeroVersionesTotales(documento.getNumeroVersionesTotales() + 1);
        }

        Documento documentoActualizado = documentoRepository.save(documento);
        log.info("Documento editado: {} version: {}", titulo, documentoActualizado.getVersion());

        registrarHistorial(documentoActualizado, usuario, HistorialDocumento.TipoOperacion.EDICION,
                "Documento actualizado a version " + documentoActualizado.getVersion(),
                versionAnterior, documentoActualizado.getVersion());

        return documentoActualizado;
    }

    public void cambiarEstadoDocumento(Long documentoId, Documento.EstadoDocumento nuevoEstado,
                                      String emailUsuario) {
        Documento documento = obtenerDocumento(documentoId);
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Documento.EstadoDocumento estadoAnterior = documento.getEstado();
        documento.setEstado(nuevoEstado);
        documentoRepository.save(documento);

        registrarHistorial(documento, usuario, HistorialDocumento.TipoOperacion.CAMBIO_ESTADO,
                "Estado cambiado de " + estadoAnterior + " a " + nuevoEstado);
    }

    public void compartirDocumento(Long documentoId, Long usuarioId, String emailUsuario) {
        Documento documento = obtenerDocumento(documentoId);
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario destino no encontrado"));
        Usuario usuarioAccion = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!documento.getUsuariosCompartido().contains(usuario)) {
            documento.getUsuariosCompartido().add(usuario);
            documentoRepository.save(documento);
            log.info("Documento {} compartido con usuario: {}", documento.getId(), usuarioId);

            registrarHistorial(documento, usuarioAccion, HistorialDocumento.TipoOperacion.COMPARTICION,
                    "Documento compartido con: " + usuario.getEmail());
        }
    }

    public List<HistorialDocumento> obtenerHistorialDocumento(Long documentoId) {
        return historialDocumentoRepository.findByDocumentoIdOrderByFechaOperacionDesc(documentoId);
    }

    private void registrarHistorial(Documento documento, Usuario usuario,
                                   HistorialDocumento.TipoOperacion tipoOperacion,
                                   String descripcion) {
        registrarHistorial(documento, usuario, tipoOperacion, descripcion, null, null);
    }

    private void registrarHistorial(Documento documento, Usuario usuario,
                                   HistorialDocumento.TipoOperacion tipoOperacion,
                                   String descripcion, Integer versionAnterior, Integer versionNueva) {
        HistorialDocumento historial = new HistorialDocumento();
        historial.setDocumento(documento);
        historial.setUsuario(usuario);
        historial.setTipoOperacion(tipoOperacion);
        historial.setDescripcion(descripcion);
        historial.setVersionAnterior(versionAnterior);
        historial.setVersionNueva(versionNueva);

        historialDocumentoRepository.save(historial);
    }
}
