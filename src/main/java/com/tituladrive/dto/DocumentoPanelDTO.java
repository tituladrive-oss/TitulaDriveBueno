package com.tituladrive.dto;

import com.tituladrive.model.DocumentoRequerido;
import com.tituladrive.model.DocumentoSubido;

public record DocumentoPanelDTO(
        DocumentoRequerido requerido,
        DocumentoSubido subido
) {}
