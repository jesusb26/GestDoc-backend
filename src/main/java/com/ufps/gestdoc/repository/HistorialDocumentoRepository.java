package com.ufps.gestdoc.repository;

import com.ufps.gestdoc.model.HistorialDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistorialDocumentoRepository extends JpaRepository<HistorialDocumento, Long> {
    List<HistorialDocumento> findByDocumentoId(Long documentoId);
    List<HistorialDocumento> findByDocumentoIdOrderByFechaOperacionDesc(Long documentoId);
}
