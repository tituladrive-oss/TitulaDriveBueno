package com.tituladrive.service;

import com.tituladrive.dto.DocumentoPanelDTO;
import com.tituladrive.dto.DriveUploadResult;
import com.tituladrive.dto.PdfValidationResult;
import com.tituladrive.model.*;
import com.tituladrive.repository.DocumentoRequeridoRepository;
import com.tituladrive.repository.DocumentoSubidoRepository;
import com.tituladrive.repository.ExpedienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentoService {

    private final DocumentoRequeridoRepository documentoRequeridoRepository;
    private final DocumentoSubidoRepository documentoSubidoRepository;
    private final ExpedienteRepository expedienteRepository;
    private final PdfValidationService pdfValidationService;
    private final DriveStorageService driveStorageService;
    private final OpcionTitulacionService opcionTitulacionService;

    public List<DocumentoPanelDTO> obtenerPanel(Expediente expediente) {
        return documentoRequeridoRepository.findAllByOrderByNumeroAsc()
                .stream()
                .filter(requerido -> opcionTitulacionService.documentoAplica(
                        requerido.getAplicaParaOpcion(),
                        expediente.getOpcionTitulacion()
                ))
                .map(requerido -> new DocumentoPanelDTO(
                        requerido,
                        documentoSubidoRepository
                                .findTopByExpedienteIdAndDocumentoRequeridoIdOrderByVersionDesc(expediente.getId(), requerido.getId())
                                .orElse(null)
                ))
                .toList();
    }

    @Transactional
    public DocumentoSubido subirDocumento(Long expedienteId, Long documentoRequeridoId, MultipartFile file) {
        Expediente expediente = expedienteRepository.findById(expedienteId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el expediente."));

        DocumentoRequerido requerido = documentoRequeridoRepository.findById(documentoRequeridoId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el documento requerido."));

        if (!opcionTitulacionService.documentoAplica(requerido.getAplicaParaOpcion(), expediente.getOpcionTitulacion())) {
            throw new IllegalArgumentException("Este documento no aplica para el método de titulación seleccionado.");
        }

        PdfValidationResult validacion = pdfValidationService.validar(file);
        if (!validacion.valido()) {
            throw new IllegalArgumentException(validacion.mensaje());
        }

        DocumentoSubido anterior = documentoSubidoRepository
                .findTopByExpedienteIdAndDocumentoRequeridoIdOrderByVersionDesc(expedienteId, documentoRequeridoId)
                .orElse(null);

        int nuevaVersion = anterior == null ? 1 : anterior.getVersion() + 1;
        String nombreFinal = generarNombreArchivo(expediente, requerido, nuevaVersion);

        DriveUploadResult driveResult = driveStorageService.subirPdf(file, nombreFinal);

        DocumentoSubido documento = new DocumentoSubido();
        documento.setExpediente(expediente);
        documento.setDocumentoRequerido(requerido);
        documento.setNombreArchivo(nombreFinal);
        documento.setDriveFileId(driveResult.fileId());
        documento.setDriveUrl(driveResult.webViewLink());
        documento.setVersion(nuevaVersion);
        documento.setEstado(nuevaVersion > 1 ? EstadoDocumento.REENVIADO : EstadoDocumento.EN_REVISION);
        documento.setFechaSubida(LocalDateTime.now());
        documento.setPesoArchivo(file.getSize());
        documento.setNumeroPaginas(validacion.numeroPaginas());
        documento.setValidacionPdf(validacion.mensaje() + " Nitidez detectada: " + String.format("%.2f", validacion.nitidez()));
        documento.setObservacionActual(null);

        return documentoSubidoRepository.save(documento);
    }

    public long contarAprobados(List<DocumentoPanelDTO> panel) {
        return panel.stream()
                .filter(item -> item.subido() != null && item.subido().getEstado() == EstadoDocumento.APROBADO)
                .count();
    }

    private String generarNombreArchivo(Expediente expediente, DocumentoRequerido requerido, int version) {
        String matricula = expediente.getEgresado().getMatricula() == null ? "SIN_MATRICULA" : expediente.getEgresado().getMatricula();
        String documento = limpiarNombre(requerido.getNumero() + "_" + requerido.getNombre());
        return matricula + "_" + documento + "_v" + version + "_" + LocalDate.now() + ".pdf";
    }

    private String limpiarNombre(String text) {
        return text
                .replace("á", "a").replace("é", "e").replace("í", "i").replace("ó", "o").replace("ú", "u")
                .replace("Á", "A").replace("É", "E").replace("Í", "I").replace("Ó", "O").replace("Ú", "U")
                .replace("ñ", "n").replace("Ñ", "N")
                .replaceAll("[^a-zA-Z0-9]+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
    }
}
