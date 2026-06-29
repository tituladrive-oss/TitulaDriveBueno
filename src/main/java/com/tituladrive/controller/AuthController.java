package com.tituladrive.controller;

import com.tituladrive.model.Rol;
import com.tituladrive.model.Usuario;
import com.tituladrive.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping("/")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam String correo,
                                @RequestParam String password,
                                HttpSession session,
                                Model model) {
        return usuarioRepository.findByCorreoAndPassword(correo, password)
                .map(usuario -> {
                    session.setAttribute("usuario", usuario);
                    if (usuario.getRol() == Rol.EGRESADO) {
                        return "redirect:/egresado";
                    }
                    return "redirect:/revisor";
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Correo o contraseña incorrectos.");
                    return "login";
                });
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
