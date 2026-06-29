package com.tituladrive.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "expedientes")
@Getter
@Setter
@NoArgsConstructor
public class Expediente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_egresado", nullable = false)
    private Usuario egresado;

    @Column(name = "opcion_titulacion")
    private String opcionTitulacion;

    @Column(name = "fecha_apertura")
    private LocalDate fechaApertura;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_general", nullable = false)
    private EstadoExpediente estadoGeneral = EstadoExpediente.EN_PROCESO;

    @Column(name = "observaciones_generales", length = 1500)
    private String observacionesGenerales;
}
