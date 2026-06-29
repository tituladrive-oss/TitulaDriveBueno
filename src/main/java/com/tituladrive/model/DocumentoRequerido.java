package com.tituladrive.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "documentos_requeridos")
@Getter
@Setter
@NoArgsConstructor
public class DocumentoRequerido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 300)
    private String nombre;

    @Column(length = 1500)
    private String descripcion;

    @Column(nullable = false)
    private boolean obligatorio = true;

    @Column(name = "aplica_para_opcion")
    private String aplicaParaOpcion = "TODAS";
}
