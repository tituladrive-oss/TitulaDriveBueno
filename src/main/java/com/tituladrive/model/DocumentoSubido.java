package com.tituladrive.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "documentos_subidos")
@Getter
@Setter
@NoArgsConstructor
public class DocumentoSubido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private Expediente expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_documento_requerido", nullable = false)
    private DocumentoRequerido documentoRequerido;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    @Column(name = "drive_file_id")
    private String driveFileId;

    @Column(name = "drive_url", length = 1000)
    private String driveUrl;

    @Column(nullable = false)
    private Integer version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDocumento estado;

    @Column(name = "fecha_subida", nullable = false)
    private LocalDateTime fechaSubida;

    @Column(name = "peso_archivo")
    private Long pesoArchivo;

    @Column(name = "numero_paginas")
    private Integer numeroPaginas;

    @Column(name = "validacion_pdf", length = 1500)
    private String validacionPdf;

    @Column(name = "observacion_actual", length = 1500)
    private String observacionActual;
}
