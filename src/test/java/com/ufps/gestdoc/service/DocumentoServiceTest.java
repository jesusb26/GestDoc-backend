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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ufps.gestdoc.model.Documento;
import com.ufps.gestdoc.model.HistorialDocumento;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.DocumentoRepository;
import com.ufps.gestdoc.repository.HistorialDocumentoRepository;
import com.ufps.gestdoc.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("DocumentoService - Pruebas unitarias")
class DocumentoServiceTest {

    @Mock
    private DocumentoRepository documentoRepository;

    @Mock
    private HistorialDocumentoRepository historialDocumentoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private DocumentoService documentoService;

    private Usuario usuario;
    private Documento documento;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("juan@ufps.edu.co");
        usuario.setNombre("Juan");

        documento = new Documento();
        documento.setId(1L);
        documento.setTitulo("Documento de prueba");
        documento.setDescripcion("Descripción");
        documento.setNombreArchivo("archivo.pdf");
        documento.setContenido("contenido".getBytes());
        documento.setTipoContenido("application/pdf");
        documento.setTamanioBytes(9L);
        documento.setUsuarioCreador(usuario);
        documento.setEstado(Documento.EstadoDocumento.BORRADOR);
        documento.setVersion(1);
        documento.setNumeroVersionesTotales(1);
    }

    // RF: Cargue de información - Crear documento
    @Test
    @DisplayName("RF: Crear documento con archivo exitosamente")
    void crearDocumentoConArchivo() {
        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(documentoRepository.save(any(Documento.class))).thenReturn(documento);

        Documento resultado = documentoService.crearDocumento(
                "juan@ufps.edu.co",
                "Documento de prueba",
                "Descripción",
                "archivo.pdf",
                "contenido".getBytes(),
                "application/pdf"
        );

        assertThat(resultado).isNotNull();
        assertThat(resultado.getEstado()).isEqualTo(Documento.EstadoDocumento.BORRADOR);
        assertThat(resultado.getVersion()).isEqualTo(1);
        verify(documentoRepository, times(1)).save(any(Documento.class));
        verify(historialDocumentoRepository, times(1)).save(any(HistorialDocumento.class));
    }

    // RF: Edición de documentación - Editar solo título (sin nuevo archivo)
    @Test
    @DisplayName("RF: Editar documento solo título no incrementa versión")
    void editarDocumentoSoloTitulo() {
        when(documentoRepository.findById(1L)).thenReturn(Optional.of(documento));
        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(documentoRepository.save(any(Documento.class))).thenReturn(documento);

        Documento resultado = documentoService.editarDocumento(
                1L,
                "Nuevo título",
                "Descripción",
                null,
                "juan@ufps.edu.co"
        );

        assertThat(resultado.getTitulo()).isEqualTo("Nuevo título");
        assertThat(resultado.getVersion()).isEqualTo(1); // No incrementa
        verify(historialDocumentoRepository, times(1)).save(any(HistorialDocumento.class));
    }

    // RF: Edición de documentación - Editar con nuevo archivo incrementa versión
    @Test
    @DisplayName("RF: Editar documento con nuevo archivo incrementa versión y versión total")
    void editarDocumentoConNuevoArchivo() {
        byte[] nuevoContenido = "nuevo contenido".getBytes();
        when(documentoRepository.findById(1L)).thenReturn(Optional.of(documento));
        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(documentoRepository.save(any(Documento.class))).thenReturn(documento);

        Documento resultado = documentoService.editarDocumento(
                1L,
                "Nuevo título",
                "Descripción",
                nuevoContenido,
                "juan@ufps.edu.co"
        );

        assertThat(resultado.getVersion()).isEqualTo(2); // Incrementa
        assertThat(resultado.getNumeroVersionesTotales()).isEqualTo(2);
        verify(historialDocumentoRepository, times(1)).save(any(HistorialDocumento.class));
    }

    // RF: Descargar documentación - Obtener documento
    @Test
    @DisplayName("RF: Obtener documento por ID para descarga")
    void obtenerDocumentoExitoso() {
        when(documentoRepository.findById(1L)).thenReturn(Optional.of(documento));

        Documento resultado = documentoService.obtenerDocumento(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getContenido()).isEqualTo("contenido".getBytes());
    }

    // RF: Compartir documentos - Compartir con usuario existente
    @Test
    @DisplayName("RF: Compartir documento con usuario existente")
    void compartirDocumentoExitoso() {
        Usuario usuarioDestino = new Usuario();
        usuarioDestino.setId(2L);
        usuarioDestino.setEmail("verificador@ufps.edu.co");

        when(documentoRepository.findById(1L)).thenReturn(Optional.of(documento));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioDestino));
        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(documentoRepository.save(any(Documento.class))).thenReturn(documento);

        documentoService.compartirDocumento(1L, 2L, "juan@ufps.edu.co");

        assertThat(documento.getUsuariosCompartido()).contains(usuarioDestino);
        verify(documentoRepository, times(1)).save(any(Documento.class));
        verify(historialDocumentoRepository, times(1)).save(any(HistorialDocumento.class));
    }

    // RF: Compartir documentos - Compartir con usuario ya compartido (no duplica)
    @Test
    @DisplayName("RF: Compartir documento con usuario ya compartido no duplica")
    void compartirDocumentoUsuarioYaCompartido() {
        Usuario usuarioDestino = new Usuario();
        usuarioDestino.setId(2L);
        documento.getUsuariosCompartido().add(usuarioDestino);

        when(documentoRepository.findById(1L)).thenReturn(Optional.of(documento));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioDestino));
        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));

        documentoService.compartirDocumento(1L, 2L, "juan@ufps.edu.co");

        // No se agrega duplicado
        assertThat(documento.getUsuariosCompartido()).hasSize(1);
        verify(documentoRepository, never()).save(any(Documento.class));
    }

    // RF: Verificación de documentos - Cambiar estado
    @Test
    @DisplayName("RF: Cambiar estado de documento a VERIFICADO")
    void cambiarEstadoDocumentoAVerificado() {
        when(documentoRepository.findById(1L)).thenReturn(Optional.of(documento));
        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(documentoRepository.save(any(Documento.class))).thenReturn(documento);

        documentoService.cambiarEstadoDocumento(1L, Documento.EstadoDocumento.VERIFICADO, "juan@ufps.edu.co");

        assertThat(documento.getEstado()).isEqualTo(Documento.EstadoDocumento.VERIFICADO);
        verify(documentoRepository, times(1)).save(any(Documento.class));
        verify(historialDocumentoRepository, times(1)).save(any(HistorialDocumento.class));
    }

    // RF: Historial de movimientos - Obtener historial
    @Test
    @DisplayName("NF: Obtener historial de documento")
    void obtenerHistorialDocumento() {
        HistorialDocumento historial = new HistorialDocumento();
        historial.setId(1L);
        historial.setDocumento(documento);
        historial.setUsuario(usuario);
        historial.setTipoOperacion(HistorialDocumento.TipoOperacion.CREACION);
        historial.setDescripcion("Documento creado");

        when(historialDocumentoRepository.findByDocumentoIdOrderByFechaOperacionDesc(1L))
                .thenReturn(List.of(historial));

        List<HistorialDocumento> resultado = documentoService.obtenerHistorialDocumento(1L);

        assertThat(resultado).isNotEmpty();
        assertThat(resultado.get(0).getTipoOperacion()).isEqualTo(HistorialDocumento.TipoOperacion.CREACION);
    }
}
