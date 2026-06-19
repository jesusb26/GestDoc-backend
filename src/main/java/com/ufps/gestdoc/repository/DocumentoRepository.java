package com.ufps.gestdoc.repository;

import com.ufps.gestdoc.model.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    List<Documento> findByUsuarioCreadorId(Long usuarioId);

    @Query("SELECT d FROM Documento d WHERE d.usuarioCreador.id = ?1 OR ?1 IN (SELECT u.id FROM d.usuariosCompartido u)")
    List<Documento> findDocumentosDelUsuarioOCompartidos(Long usuarioId);

    @Query("SELECT d FROM Documento d WHERE (d.usuarioCreador.id = ?1 OR ?1 IN (SELECT u.id FROM d.usuariosCompartido u)) AND d.estado = ?2")
    List<Documento> findDocumentosDelUsuarioOCompartidosPorEstado(Long usuarioId, Documento.EstadoDocumento estado);

    List<Documento> findByFlujoId(Long flujoId);
}
