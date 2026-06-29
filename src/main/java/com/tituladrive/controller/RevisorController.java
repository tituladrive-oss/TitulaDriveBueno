package com.tituladrive.controller;

import com.tituladrive.dto.DocumentoPanelDTO;
import com.tituladrive.model.*;
import com.tituladrive.repository.DocumentoSubidoRepository;
import com.tituladrive.repository.ExpedienteRepository;
import com.tituladrive.service.DocumentoService;
import com.tituladrive.service.RevisionService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class RevisorController {

    private final ExpedienteRepository expedienteRepository;
    private final DocumentoSubidoRepository documentoSubidoRepository;
    private final DocumentoService documentoService;
    private final RevisionService revisionService;

    @GetMapping("/revisor")
    public String panelRevisor(HttpSession session, Model model) {
        Usuario usuario = obtenerRevisor(session);
        if (usuario == null) return "redirect:/";

        model.addAttribute("usuario", usuario);
        model.addAttribute("expedientes", expedienteRepository.findAllByOrderByFechaAperturaDesc());
        model.addAttribute("pendientes", documentoSubidoRepository.findByEstadoOrderByFechaSubidaDesc(EstadoDocumento.EN_REVISION));
        model.addAttribute("reenviados", documentoSubidoRepository.findByEstadoOrderByFechaSubidaDesc(EstadoDocumento.REENVIADO));
        return "revisor";
    }

    @GetMapping("/revisor/expediente/{id}")
    public String verExpediente(@PathVariable Long id, HttpSession session, Model model) {
        Usuario usuario = obtenerRevisor(session);
        if (usuario == null) return "redirect:/";

        Expediente expediente = expedienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el expediente."));

        List<DocumentoPanelDTO> panel = documentoService.obtenerPanel(expediente);
        model.addAttribute("usuario", usuario);
        model.addAttribute("expediente", expediente);
        model.addAttribute("panel", panel);
        model.addAttribute("resultados", ResultadoRevision.values());
        return "expediente";
    }

    @PostMapping("/revisor/documento/{id}/revisar")
    public String revisarDocumento(@PathVariable Long id,
                                   @RequestParam ResultadoRevision resultado,
                                   @RequestParam(required = false) String comentario,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Usuario usuario = obtenerRevisor(session);
        if (usuario == null) return "redirect:/";

        try {
            revisionService.revisar(id, usuario, resultado, comentario);
            Long expedienteId = documentoSubidoRepository.findById(id).orElseThrow().getExpediente().getId();
            redirectAttributes.addFlashAttribute("ok", "Revisión guardada correctamente.");
            return "redirect:/revisor/expediente/" + expedienteId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/revisor";
        }
    }

    private Usuario obtenerRevisor(HttpSession session) {
        Object user = session.getAttribute("usuario");
        if (!(user instanceof Usuario usuario)) return null;
        if (usuario.getRol() != Rol.REVISOR) return null;
        return usuario;
    }
}
