package com.tituladrive.repository;

import com.tituladrive.model.DocumentoRequerido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentoRequeridoRepository extends JpaRepository<DocumentoRequerido, Long> {
    List<DocumentoRequerido> findAllByOrderByNumeroAsc();
}
