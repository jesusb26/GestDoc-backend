package com.ufps.gestdoc.repository;

import com.ufps.gestdoc.model.EstadoFlujoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstadoFlujoDocumentoRepository extends JpaRepository<EstadoFlujoDocumento, Long> {
    Optional<EstadoFlujoDocumento> findByFlujoIdAndDocumentoId(Long flujoId, Long documentoId);
    List<EstadoFlujoDocumento> findByFlujoId(Long flujoId);
    List<EstadoFlujoDocumento> findByDocumentoId(Long documentoId);
}
