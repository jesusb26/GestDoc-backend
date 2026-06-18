package com.ufps.gestdoc.repository;

import com.ufps.gestdoc.model.Flujo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlujoRepository extends JpaRepository<Flujo, Long> {
    List<Flujo> findByUsuarioCreadorId(Long usuarioId);
    List<Flujo> findByEstado(Flujo.EstadoFlujo estado);
    List<Flujo> findByActivoTrue();
}
