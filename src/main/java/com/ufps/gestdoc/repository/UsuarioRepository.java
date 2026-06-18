package com.ufps.gestdoc.repository;

import com.ufps.gestdoc.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByDocumento(String documento);
    Boolean existsByEmail(String email);
    Boolean existsByDocumento(String documento);
}
