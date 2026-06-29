package com.tituladrive.service;

import com.tituladrive.model.*;
import com.tituladrive.repository.DocumentoSubidoRepository;
import com.tituladrive.repository.RevisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RevisionService {

    private final DocumentoSubidoRepository documentoSubidoRepository;
    private final RevisionRepository revisionRepository;

    @Transactional
    public void revisar(Long documentoSubidoId, Usuario revisor, ResultadoRevision resultado, String comentario) {
        DocumentoSubido documento = documentoSubidoRepository.findById(documentoSubidoId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el documento."));

        Revision revision = new Revision();
        revision.setDocumentoSubido(documento);
        revision.setRevisor(revisor);
        revision.setResultado(resultado);
        revision.setComentario(comentario);
        revision.setFechaRevision(LocalDateTime.now());
        revisionRepository.save(revision);

        documento.setEstado(convertirEstado(resultado));
        documento.setObservacionActual(comentario);
        documentoSubidoRepository.save(documento);
    }

    private EstadoDocumento convertirEstado(ResultadoRevision resultado) {
        return switch (resultado) {
            case APROBADO -> EstadoDocumento.APROBADO;
            case REQUIERE_CORRECCION -> EstadoDocumento.REQUIERE_CORRECCION;
            case ILEGIBLE_BORROSO -> EstadoDocumento.ILEGIBLE_BORROSO;
            case DOCUMENTO_INCORRECTO -> EstadoDocumento.DOCUMENTO_INCORRECTO;
            case INVALIDO -> EstadoDocumento.PDF_INVALIDO;
        };
    }
}
