package com.ufps.gestdoc.service;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ufps.gestdoc.dto.LoginRequest;
import com.ufps.gestdoc.dto.LoginResponse;
import com.ufps.gestdoc.dto.RegistroRequest;
import com.ufps.gestdoc.dto.UsuarioDTO;
import com.ufps.gestdoc.exception.BadRequestException;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.UsuarioRepository;
import com.ufps.gestdoc.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - Pruebas unitarias")
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private RegistroRequest registroRequest;
    private LoginRequest loginRequest;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        registroRequest = new RegistroRequest();
        registroRequest.setNombre("Juan");
        registroRequest.setApellido("Pérez");
        registroRequest.setEmail("juan@ufps.edu.co");
        registroRequest.setDocumento("123456789");
        registroRequest.setPassword("Password123!");
        registroRequest.setPasswordConfirm("Password123!");
        registroRequest.setTelefono("3214567890");
        registroRequest.setDepartamento("TI");
        registroRequest.setCargo("Analista");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("juan@ufps.edu.co");
        loginRequest.setPassword("Password123!");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Juan");
        usuario.setApellido("Pérez");
        usuario.setEmail("juan@ufps.edu.co");
        usuario.setDocumento("123456789");
        usuario.setPassword("encodedPassword");
        usuario.setRol(Usuario.Rol.RECEPCIONISTA);
        usuario.setActivo(true);
        usuario.setVerificadoPorDosFactores(true);
    }

    // RF1: Creación de perfil y registro de usuario - Registro exitoso
    @Test
    @DisplayName("RF1: Registro exitoso con datos válidos")
    void registroExitoso() {
        when(usuarioRepository.existsByEmail(registroRequest.getEmail())).thenReturn(false);
        when(usuarioRepository.existsByDocumento(registroRequest.getDocumento())).thenReturn(false);
        when(passwordEncoder.encode(registroRequest.getPassword())).thenReturn("encodedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        UsuarioDTO resultado = authService.registro(registroRequest);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getEmail()).isEqualTo("juan@ufps.edu.co");
        assertThat(resultado.getRol()).isEqualTo("RECEPCIONISTA");
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    // RF1: Registro con email duplicado
    @Test
    @DisplayName("RF1: Registro falla por email duplicado")
    void registroEmailDuplicado() {
        when(usuarioRepository.existsByEmail(registroRequest.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authService.registro(registroRequest))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("El email ya está registrado");

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    // RF1: Registro con contraseñas no coinciden
    @Test
    @DisplayName("RF1: Registro falla por contraseñas no coinciden")
    void registroContrasenasNoCoinciden() {
        registroRequest.setPasswordConfirm("otraPassword");

        assertThatThrownBy(() -> authService.registro(registroRequest))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Las contraseñas no coinciden");

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    // RF: Autenticación - Login exitoso
    @Test
    @DisplayName("RF: Login exitoso con credenciales válidas")
    void loginExitoso() {
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(usuarioRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(usuario));
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");

        LoginResponse resultado = authService.login(loginRequest);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getToken()).isEqualTo("jwt-token");
        assertThat(resultado.getEmail()).isEqualTo("juan@ufps.edu.co");
        assertThat(resultado.getRol()).isEqualTo("RECEPCIONISTA");
        assertThat(resultado.getRequiereVerificacionDosFactores()).isFalse();
        verify(usuarioRepository, times(1)).save(usuario);
        assertThat(usuario.getUltimoAcceso()).isNotNull();
    }

    // RF: Gestión de perfil - Obtener perfil
    @Test
    @DisplayName("RF: Obtener perfil de usuario existente")
    void obtenerPerfilExitoso() {
        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));

        UsuarioDTO resultado = authService.obtenerPerfil("juan@ufps.edu.co");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Juan");
        assertThat(resultado.getEmail()).isEqualTo("juan@ufps.edu.co");
    }

    // RF: Gestión de perfil - Actualizar perfil
    @Test
    @DisplayName("RF: Actualizar perfil exitosamente")
    void actualizarPerfilExitoso() {
        UsuarioDTO usuarioDTO = new UsuarioDTO();
        usuarioDTO.setNombre("Juan Carlos");
        usuarioDTO.setApellido("Pérez Gómez");
        usuarioDTO.setTelefono("3219876543");
        usuarioDTO.setDepartamento("Sistemas");
        usuarioDTO.setCargo("Jefe");

        when(usuarioRepository.findByEmail("juan@ufps.edu.co")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        UsuarioDTO resultado = authService.actualizarPerfil("juan@ufps.edu.co", usuarioDTO);

        assertThat(resultado).isNotNull();
        verify(usuarioRepository, times(1)).save(usuario);
    }
}