package com.ufps.gestdoc.service;

import com.ufps.gestdoc.exception.ResourceNotFoundException;
import com.ufps.gestdoc.model.Documento;
import com.ufps.gestdoc.model.Firma;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.DocumentoRepository;
import com.ufps.gestdoc.repository.FirmaRepository;
import com.ufps.gestdoc.repository.UsuarioRepository;
import com.ufps.gestdoc.util.CodigoVerificacionUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class FirmaService {

    private FirmaRepository firmaRepository;
    private DocumentoRepository documentoRepository;
    private UsuarioRepository usuarioRepository;
    private EmailService emailService;

    public Firma crearFirmaParaDocumento(Long documentoId, Long usuarioId) {
        Documento documento = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento no encontrado"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Firma firma = new Firma();
        firma.setDocumento(documento);
        firma.setUsuario(usuario);
        firma.setTokenFirma(CodigoVerificacionUtil.generarTokenFirma());
        firma.setEstado(Firma.EstadoFirma.PENDIENTE);
        firma.setFechaExpiracion(LocalDateTime.now().plusDays(7));

        Firma firmaGuardada = firmaRepository.save(firma);
        log.info("Firma creada para documento: {} usuario: {}", documentoId, usuarioId);

        emailService.enviarNotificacionNuevaFirma(usuario.getEmail(), documento.getTitulo());
        return firmaGuardada;
    }

    public Firma obtenerFirmaByToken(String token) {
        return firmaRepository.findByTokenFirma(token)
                .orElseThrow(() -> new ResourceNotFoundException("Token de firma no encontrado"));
    }

    public Firma firmarDocumento(String token, String razonFirma, String datosFirma) {
        Firma firma = obtenerFirmaByToken(token);

        if (LocalDateTime.now().isAfter(firma.getFechaExpiracion())) {
            firma.setEstado(Firma.EstadoFirma.EXPIRADO);
            firmaRepository.save(firma);
            throw new ResourceNotFoundException("Token de firma expirado");
        }

        firma.setEstado(Firma.EstadoFirma.FIRMADO);
        firma.setFechaFirma(LocalDateTime.now());
        firma.setRazonFirma(razonFirma);
        firma.setDatosFirma(datosFirma);

        Firma firmaActualizada = firmaRepository.save(firma);
        log.info("Documento firmado por usuario: {}", firma.getUsuario().getId());

        firma.getDocumento().setEstado(Documento.EstadoDocumento.VERIFICADO);
        documentoRepository.save(firma.getDocumento());

        return firmaActualizada;
    }

    public Firma rechazarFirma(String token, String razonRechazo) {
        Firma firma = obtenerFirmaByToken(token);

        if (LocalDateTime.now().isAfter(firma.getFechaExpiracion())) {
            firma.setEstado(Firma.EstadoFirma.EXPIRADO);
            firmaRepository.save(firma);
            throw new ResourceNotFoundException("Token de firma expirado");
        }

        firma.setEstado(Firma.EstadoFirma.RECHAZADO);
        firma.setRazonFirma(razonRechazo);

        Firma firmaActualizada = firmaRepository.save(firma);
        log.info("Firma rechazada para documento: {}", firma.getDocumento().getId());

        firma.getDocumento().setEstado(Documento.EstadoDocumento.RECHAZADO);
        documentoRepository.save(firma.getDocumento());

        return firmaActualizada;
    }

    public List<Firma> obtenerFirmasPendientes(Long usuarioId) {
        return firmaRepository.findByDocumentoIdAndEstado(usuarioId, Firma.EstadoFirma.PENDIENTE);
    }

    public List<Firma> obtenerFirmasDelUsuario(Long usuarioId) {
        return firmaRepository.findByUsuarioId(usuarioId);
    }

    public List<Firma> obtenerFirmasDelDocumento(Long documentoId) {
        return firmaRepository.findByDocumentoId(documentoId);
    }
}
