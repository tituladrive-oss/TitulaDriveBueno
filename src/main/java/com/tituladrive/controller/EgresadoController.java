package com.tituladrive.controller;

import com.tituladrive.dto.DocumentoPanelDTO;
import com.tituladrive.model.EstadoExpediente;
import com.tituladrive.model.Rol;
import com.tituladrive.model.Expediente;
import com.tituladrive.model.Usuario;
import com.tituladrive.repository.ExpedienteRepository;
import com.tituladrive.service.DocumentoService;
import com.tituladrive.service.OpcionTitulacionService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class EgresadoController {

    private final ExpedienteRepository expedienteRepository;
    private final DocumentoService documentoService;
    private final OpcionTitulacionService opcionTitulacionService;

    @GetMapping("/egresado")
    public String panelEgresado(HttpSession session, Model model) {
        Usuario usuario = obtenerEgresado(session);
        if (usuario == null) return "redirect:/";

        Expediente expediente = expedienteRepository.findByEgresadoId(usuario.getId())
                .orElseGet(() -> crearExpediente(usuario));

        List<DocumentoPanelDTO> panel = documentoService.obtenerPanel(expediente);
        long aprobados = documentoService.contarAprobados(panel);

        model.addAttribute("usuario", usuario);
        model.addAttribute("expediente", expediente);
        model.addAttribute("panel", panel);
        model.addAttribute("aprobados", aprobados);
        model.addAttribute("total", panel.size());
        model.addAttribute("porcentaje", panel.isEmpty() ? 0 : (aprobados * 100) / panel.size());
        model.addAttribute("opcionesTitulacion", opcionTitulacionService.obtenerOpciones());
        return "egresado";
    }

    @PostMapping("/egresado/opcion")
    public String actualizarOpcion(@RequestParam String opcionTitulacion,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Usuario usuario = obtenerEgresado(session);
        if (usuario == null) return "redirect:/";

        if (!opcionTitulacionService.esOpcionValida(opcionTitulacion)) {
            redirectAttributes.addFlashAttribute("error", "Selecciona un método de titulación válido.");
            return "redirect:/egresado";
        }

        Expediente expediente = expedienteRepository.findByEgresadoId(usuario.getId())
                .orElseGet(() -> crearExpediente(usuario));
        expediente.setOpcionTitulacion(opcionTitulacion.trim());
        expedienteRepository.save(expediente);

        redirectAttributes.addFlashAttribute("ok", "Método de titulación actualizado. La lista de documentos se ajustó automáticamente.");
        return "redirect:/egresado";
    }

    @PostMapping("/egresado/subir/{idDocumentoRequerido}")
    public String subirDocumento(@PathVariable Long idDocumentoRequerido,
                                 MultipartFile archivo,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Usuario usuario = obtenerEgresado(session);
        if (usuario == null) return "redirect:/";

        Expediente expediente = expedienteRepository.findByEgresadoId(usuario.getId())
                .orElseGet(() -> crearExpediente(usuario));

        try {
            documentoService.subirDocumento(expediente.getId(), idDocumentoRequerido, archivo);
            redirectAttributes.addFlashAttribute("ok", "PDF subido correctamente. Quedó pendiente de revisión.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/egresado";
    }

    private Expediente crearExpediente(Usuario usuario) {
        Expediente expediente = new Expediente();
        expediente.setEgresado(usuario);
        expediente.setFechaApertura(LocalDate.now());
        expediente.setOpcionTitulacion("Pendiente de definir");
        expediente.setEstadoGeneral(EstadoExpediente.EN_PROCESO);
        return expedienteRepository.save(expediente);
    }

    private Usuario obtenerEgresado(HttpSession session) {
        Object user = session.getAttribute("usuario");
        if (!(user instanceof Usuario usuario)) return null;
        if (usuario.getRol() != Rol.EGRESADO) return null;
        return usuario;
    }
}
