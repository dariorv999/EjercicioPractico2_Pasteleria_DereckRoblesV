package com.robles.pasteleria.controller;

import com.robles.pasteleria.domain.Usuario;
import com.robles.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public UsuarioController(UsuarioService usuarioService,
            MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("roles", usuarioService.getRoles());
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("totalActivos", usuarios.stream().filter(Usuario::isActivo).count());
        return "/usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario,
            BindingResult bindingResult,
            @RequestParam(name = "idRoles", required = false) List<Integer> idRoles,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return regresar(usuario.getIdUsuario());
        }
        try {
            usuarioService.save(usuario, idRoles);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error04", null, Locale.getDefault()));
            return regresar(usuario.getIdUsuario());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return regresar(usuario.getIdUsuario());
        }
        return "redirect:/usuarios/listado";
    }

    @PostMapping("/activar")
    public String activar(@RequestParam Integer idUsuario, Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            if (esUsuarioActual(idUsuario, auth)) {
                throw new IllegalStateException();
            }
            Usuario usuario = usuarioService.cambiarEstado(idUsuario);
            String clave = usuario.isActivo() ? "usuario.activado" : "usuario.desactivado";
            redirectAttributes.addFlashAttribute("todoOk", String.format(
                    messageSource.getMessage(clave, null, Locale.getDefault()), usuario.getUsername()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error01", null, Locale.getDefault()));
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error05", null, Locale.getDefault()));
        }
        return "redirect:/usuarios/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idUsuario, Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            if (esUsuarioActual(idUsuario, auth)) {
                redirectAttributes.addFlashAttribute("error",
                        messageSource.getMessage("usuario.error05", null, Locale.getDefault()));
                return "redirect:/usuarios/listado";
            }
            usuarioService.delete(idUsuario);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.eliminado", null, Locale.getDefault()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error01", null, Locale.getDefault()));
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error02", null, Locale.getDefault()));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error03", null, Locale.getDefault()));
        }
        return "redirect:/usuarios/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(@PathVariable("idUsuario") Integer idUsuario,
            Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuario(idUsuario);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error01", null, Locale.getDefault()));
            return "redirect:/usuarios/listado";
        }
        Usuario usuario = usuarioOpt.get();
        usuario.setPassword("");
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", usuarioService.getRoles());
        return "/usuario/modifica";
    }

    private boolean esUsuarioActual(Integer idUsuario, Authentication auth) {
        return usuarioService.getUsuario(idUsuario)
                .map(u -> u.getUsername().equals(auth.getName()))
                .orElse(false);
    }

    private String regresar(Integer idUsuario) {
        return idUsuario == null ? "redirect:/usuarios/listado" : "redirect:/usuarios/modificar/" + idUsuario;
    }
}