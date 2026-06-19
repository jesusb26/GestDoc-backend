package com.ufps.gestdoc.service;

import com.ufps.gestdoc.dto.RegistroRequest;
import com.ufps.gestdoc.dto.LoginRequest;
import com.ufps.gestdoc.dto.LoginResponse;
import com.ufps.gestdoc.dto.UsuarioDTO;
import com.ufps.gestdoc.exception.BadRequestException;
import com.ufps.gestdoc.exception.ResourceNotFoundException;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.UsuarioRepository;
import com.ufps.gestdoc.security.JwtTokenProvider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class AuthService {

    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtTokenProvider jwtTokenProvider;

    public UsuarioDTO registro(RegistroRequest registroRequest) {
        if (!registroRequest.getPassword().equals(registroRequest.getPasswordConfirm())) {
            throw new BadRequestException("Las contraseñas no coinciden");
        }

        if (usuarioRepository.existsByEmail(registroRequest.getEmail())) {
            throw new BadRequestException("El email ya está registrado");
        }

        if (registroRequest.getDocumento() != null &&
            usuarioRepository.existsByDocumento(registroRequest.getDocumento())) {
            throw new BadRequestException("El documento ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(registroRequest.getNombre());
        usuario.setApellido(registroRequest.getApellido());
        usuario.setEmail(registroRequest.getEmail());
        usuario.setDocumento(registroRequest.getDocumento());
        usuario.setPassword(passwordEncoder.encode(registroRequest.getPassword()));
        usuario.setTelefono(registroRequest.getTelefono());
        usuario.setDepartamento(registroRequest.getDepartamento());
        usuario.setCargo(registroRequest.getCargo());
        usuario.setRol(Usuario.Rol.RECEPCIONISTA);
        usuario.setActivo(true);
        usuario.setVerificadoPorDosFactores(true);
        usuario.setCodigoDosFactores(null);
        usuario.setFechaExpiracionDosFactores(null);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        log.info("Usuario registrado exitosamente: {}", usuarioGuardado.getEmail());

        return UsuarioDTO.fromEntity(usuarioGuardado);
    }

    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        Usuario usuario = usuarioRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        usuario.setUltimoAcceso(LocalDateTime.now());
        usuario.setVerificadoPorDosFactores(true);
        usuario.setCodigoDosFactores(null);
        usuario.setFechaExpiracionDosFactores(null);
        usuarioRepository.save(usuario);

        String token = jwtTokenProvider.generateToken(authentication);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsuarioId(usuario.getId());
        response.setEmail(usuario.getEmail());
        response.setNombre(usuario.getNombre());
        response.setApellido(usuario.getApellido());
        response.setRol(usuario.getRol().toString());
        response.setRequiereVerificacionDosFactores(false);
        response.setCodigoVerificacionEnviado(null);

        return response;
    }

    public UsuarioDTO obtenerPerfil(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return UsuarioDTO.fromEntity(usuario);
    }

    public UsuarioDTO actualizarPerfil(String email, UsuarioDTO usuarioDTO) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setApellido(usuarioDTO.getApellido());
        usuario.setTelefono(usuarioDTO.getTelefono());
        usuario.setDepartamento(usuarioDTO.getDepartamento());
        usuario.setCargo(usuarioDTO.getCargo());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        log.info("Perfil actualizado para: {}", email);

        return UsuarioDTO.fromEntity(usuarioActualizado);
    }
}
