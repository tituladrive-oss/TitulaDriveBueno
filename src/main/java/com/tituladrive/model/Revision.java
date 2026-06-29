package com.tituladrive.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "revisiones")
@Getter
@Setter
@NoArgsConstructor
public class Revision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_documento_subido", nullable = false)
    private DocumentoSubido documentoSubido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_revisor", nullable = false)
    private Usuario revisor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResultadoRevision resultado;

    @Column(length = 1500)
    private String comentario;

    @Column(name = "fecha_revision", nullable = false)
    private LocalDateTime fechaRevision;
}
