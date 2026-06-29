package com.tituladrive.repository;

import com.tituladrive.model.DocumentoSubido;
import com.tituladrive.model.EstadoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentoSubidoRepository extends JpaRepository<DocumentoSubido, Long> {
    Optional<DocumentoSubido> findTopByExpedienteIdAndDocumentoRequeridoIdOrderByVersionDesc(Long expedienteId, Long documentoRequeridoId);
    List<DocumentoSubido> findByExpedienteIdOrderByDocumentoRequeridoNumeroAscVersionDesc(Long expedienteId);
    List<DocumentoSubido> findByEstadoOrderByFechaSubidaDesc(EstadoDocumento estado);
}
