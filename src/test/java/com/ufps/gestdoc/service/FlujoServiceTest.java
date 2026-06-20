package com.ufps.gestdoc.service;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ufps.gestdoc.model.Flujo;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.FlujoRepository;
import com.ufps.gestdoc.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("FlujoService - Pruebas unitarias")
class FlujoServiceTest {

    @Mock
    private FlujoRepository flujoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private FlujoService flujoService;

    private Usuario usuario;
    private Flujo flujo;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("admin@ufps.edu.co");

        flujo = new Flujo();
        flujo.setId(1L);
        flujo.setNombre("Flujo de aprobación");
        flujo.setDescripcion("Flujo para aprobar documentos");
        flujo.setUsuarioCreador(usuario);
        flujo.setEstado(Flujo.EstadoFlujo.BORRADOR);
        flujo.setVersion(1);
        flujo.setActivo(true);
    }

    // RF: Creación de flujos - Crear flujo
    @Test
    @DisplayName("RF: Crear flujo exitosamente")
    void crearFlujoExitoso() {
        when(usuarioRepository.findByEmail("admin@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(flujoRepository.save(any(Flujo.class))).thenReturn(flujo);

        Flujo resultado = flujoService.crearFlujo("Flujo de aprobación", "Flujo para aprobar documentos", "admin@ufps.edu.co");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getEstado()).isEqualTo(Flujo.EstadoFlujo.BORRADOR);
        assertThat(resultado.getVersion()).isEqualTo(1);
        assertThat(resultado.getActivo()).isTrue();
        verify(flujoRepository, times(1)).save(any(Flujo.class));
    }

    // RF: Creación de flujos - Actualizar flujo con estructura JSON
    @Test
    @DisplayName("RF: Actualizar flujo con estructura JSON incrementa versión")
    void actualizarFlujoConEstructura() {
        when(flujoRepository.findById(1L)).thenReturn(Optional.of(flujo));
        when(flujoRepository.save(any(Flujo.class))).thenReturn(flujo);

        Flujo resultado = flujoService.actualizarFlujo(
                1L,
                "Nuevo nombre",
                "Nueva descripción",
                "{\"nodos\": []}"
        );

        assertThat(resultado.getVersion()).isEqualTo(2);
        assertThat(resultado.getEstructuraJson()).isEqualTo("{\"nodos\": []}");
        verify(flujoRepository, times(1)).save(any(Flujo.class));
    }

    // RF: Creación de flujos - Actualizar flujo sin estructura JSON (no incrementa versión)
    @Test
    @DisplayName("RF: Actualizar flujo sin estructura JSON no incrementa versión")
    void actualizarFlujoSinEstructura() {
        when(flujoRepository.findById(1L)).thenReturn(Optional.of(flujo));
        when(flujoRepository.save(any(Flujo.class))).thenReturn(flujo);

        Flujo resultado = flujoService.actualizarFlujo(
                1L,
                "Nuevo nombre",
                "Nueva descripción",
                null
        );

        assertThat(resultado.getVersion()).isEqualTo(1); // No incrementa
        verify(flujoRepository, times(1)).save(any(Flujo.class));
    }

    // RF: Creación de flujos - Publicar flujo
    @Test
    @DisplayName("RF: Publicar flujo exitosamente")
    void publicarFlujoExitoso() {
        when(flujoRepository.findById(1L)).thenReturn(Optional.of(flujo));
        when(flujoRepository.save(any(Flujo.class))).thenReturn(flujo);

        Flujo resultado = flujoService.publicarFlujo(1L);

        assertThat(resultado.getEstado()).isEqualTo(Flujo.EstadoFlujo.PUBLICADO);
        assertThat(resultado.getFechaPublicacion()).isNotNull();
        verify(flujoRepository, times(1)).save(any(Flujo.class));
    }

    // RF: Creación de flujos - Pausar flujo
    @Test
    @DisplayName("RF: Pausar flujo exitosamente")
    void pausarFlujoExitoso() {
        when(flujoRepository.findById(1L)).thenReturn(Optional.of(flujo));
        when(flujoRepository.save(any(Flujo.class))).thenReturn(flujo);

        Flujo resultado = flujoService.pausarFlujo(1L);

        assertThat(resultado.getEstado()).isEqualTo(Flujo.EstadoFlujo.PAUSADO);
        verify(flujoRepository, times(1)).save(any(Flujo.class));
    }

    // RF: Creación de flujos - Eliminar flujo (desactivación lógica)
    @Test
    @DisplayName("RF: Eliminar flujo (desactivación lógica)")
    void eliminarFlujoExitoso() {
        when(flujoRepository.findById(1L)).thenReturn(Optional.of(flujo));
        when(flujoRepository.save(any(Flujo.class))).thenReturn(flujo);

        flujoService.eliminarFlujo(1L);

        assertThat(flujo.getActivo()).isFalse();
        verify(flujoRepository, times(1)).save(any(Flujo.class));
    }

    // RF: Obtener flujos del usuario
    @Test
    @DisplayName("RF: Obtener flujos del usuario")
    void obtenerFlujosDelUsuario() {
        when(usuarioRepository.findByEmail("admin@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(flujoRepository.findByUsuarioCreadorId(1L)).thenReturn(List.of(flujo));

        List<Flujo> resultado = flujoService.obtenerFlujosDelUsuario("admin@ufps.edu.co");

        assertThat(resultado).isNotEmpty();
        assertThat(resultado.get(0).getUsuarioCreador().getId()).isEqualTo(1L);
    }
}
