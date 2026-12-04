package com.robles.pasteleria.controller;

import com.robles.pasteleria.domain.Usuario;
import com.robles.pasteleria.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/registro")
public class RegistroController {
    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "/registro/nuevo";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(@Valid Usuario usuario, BindingResult bindingResult, Model model) {
        if (usuario.getPassword() == null || usuario.getPassword().length() < 6) {
            bindingResult.rejectValue("password", "registro.password", "La contraseña debe tener al menos 6 caracteres.");
        }
        if (!bindingResult.hasFieldErrors("username") && registroService.existeUsername(usuario.getUsername())) {
            bindingResult.rejectValue("username", "registro.username", "Ese usuario ya está registrado.");
        }
        if (!bindingResult.hasFieldErrors("correo") && registroService.existeCorreo(usuario.getCorreo())) {
            bindingResult.rejectValue("correo", "registro.correo", "Ese correo ya está registrado.");
        }
        if (bindingResult.hasErrors()) {
            usuario.setPassword("");
            return "/registro/nuevo";
        }
        registroService.crearUsuario(model, usuario);
        return "/registro/salida";
    }

    @GetMapping("/activacion/{token}")
    public String activar(@PathVariable("token") String token, Model model) {
        registroService.activar(model, token);
        return "/registro/salida";
    }
}