package com.tituladrive.repository;

import com.tituladrive.model.Expediente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpedienteRepository extends JpaRepository<Expediente, Long> {
    Optional<Expediente> findByEgresadoId(Long idEgresado);
    List<Expediente> findAllByOrderByFechaAperturaDesc();
}
