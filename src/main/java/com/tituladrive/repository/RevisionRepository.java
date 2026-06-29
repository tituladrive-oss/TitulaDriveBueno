package com.tituladrive.repository;

import com.tituladrive.model.Revision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RevisionRepository extends JpaRepository<Revision, Long> {
    List<Revision> findByDocumentoSubidoIdOrderByFechaRevisionDesc(Long documentoSubidoId);
}
