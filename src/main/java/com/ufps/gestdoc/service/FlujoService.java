package com.ufps.gestdoc.service;

import com.ufps.gestdoc.exception.ResourceNotFoundException;
import com.ufps.gestdoc.model.Flujo;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.FlujoRepository;
import com.ufps.gestdoc.repository.UsuarioRepository;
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
public class FlujoService {

    private FlujoRepository flujoRepository;
    private UsuarioRepository usuarioRepository;

    public Flujo crearFlujo(String nombre, String descripcion, String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Flujo flujo = new Flujo();
        flujo.setNombre(nombre);
        flujo.setDescripcion(descripcion);
        flujo.setUsuarioCreador(usuario);
        flujo.setEstado(Flujo.EstadoFlujo.BORRADOR);
        flujo.setVersion(1);
        flujo.setActivo(true);

        Flujo flujoGuardado = flujoRepository.save(flujo);
        log.info("Flujo creado: {} por usuario: {}", nombre, emailUsuario);
        return flujoGuardado;
    }

    public Flujo obtenerFlujo(Long flujoId) {
        return flujoRepository.findById(flujoId)
                .orElseThrow(() -> new ResourceNotFoundException("Flujo no encontrado"));
    }

    public List<Flujo> obtenerFlujosDelUsuario(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return flujoRepository.findByUsuarioCreadorId(usuario.getId());
    }

    public List<Flujo> obtenerFlujosPublicados() {
        return flujoRepository.findByEstado(Flujo.EstadoFlujo.PUBLICADO);
    }

    public Flujo actualizarFlujo(Long flujoId, String nombre, String descripcion, String estructuraJson) {
        Flujo flujo = obtenerFlujo(flujoId);
        
        flujo.setNombre(nombre);
        flujo.setDescripcion(descripcion);
        if (estructuraJson != null) {
            flujo.setEstructuraJson(estructuraJson);
            flujo.setVersion(flujo.getVersion() + 1);
        }

        Flujo flujoActualizado = flujoRepository.save(flujo);
        log.info("Flujo actualizado: {}", nombre);
        return flujoActualizado;
    }

    public Flujo publicarFlujo(Long flujoId) {
        Flujo flujo = obtenerFlujo(flujoId);
        flujo.setEstado(Flujo.EstadoFlujo.PUBLICADO);
        flujo.setFechaPublicacion(LocalDateTime.now());

        Flujo flujoPublicado = flujoRepository.save(flujo);
        log.info("Flujo publicado: {}", flujo.getNombre());
        return flujoPublicado;
    }

    public Flujo pausarFlujo(Long flujoId) {
        Flujo flujo = obtenerFlujo(flujoId);
        flujo.setEstado(Flujo.EstadoFlujo.PAUSADO);

        Flujo flujoPausado = flujoRepository.save(flujo);
        log.info("Flujo pausado: {}", flujo.getNombre());
        return flujoPausado;
    }

    public void eliminarFlujo(Long flujoId) {
        Flujo flujo = obtenerFlujo(flujoId);
        flujo.setActivo(false);
        flujoRepository.save(flujo);
        log.info("Flujo desactivado: {}", flujo.getNombre());
    }
}
