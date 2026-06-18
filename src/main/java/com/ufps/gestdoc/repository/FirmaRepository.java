package com.ufps.gestdoc.repository;

import com.ufps.gestdoc.model.Firma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FirmaRepository extends JpaRepository<Firma, Long> {
    Optional<Firma> findByTokenFirma(String tokenFirma);
    List<Firma> findByDocumentoId(Long documentoId);
    List<Firma> findByUsuarioId(Long usuarioId);
    List<Firma> findByDocumentoIdAndEstado(Long documentoId, Firma.EstadoFirma estado);
}
