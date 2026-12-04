package com.robles.pasteleria.controller;

import com.robles.pasteleria.domain.Postre;
import com.robles.pasteleria.service.CategoriaPostreService;
import com.robles.pasteleria.service.PostreService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/postres")
public class PostreController {
    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;
    private final MessageSource messageSource;

    public PostreController(PostreService postreService, CategoriaPostreService categoriaService, MessageSource messageSource) {
        this.postreService = postreService;
        this.categoriaService = categoriaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(required = false) Integer idCategoria, Model model) {
        var postres = idCategoria == null
                ? postreService.getPostres(true)
                : postreService.consultaDerivada(idCategoria);
        model.addAttribute("postres", postres);
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        model.addAttribute("idCategoriaActual", idCategoria);
        return "/postre/catalogo";
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var postres = postreService.getPostres(false);
        model.addAttribute("postres", postres);
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        model.addAttribute("totalPostres", postres.size());
        return "/postre/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Postre postre, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return regresar(postre.getIdPostre());
        }
        try {
            postreService.save(postre);
            redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return regresar(postre.getIdPostre());
        }
        return "redirect:/postres/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idPostre, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            postreService.delete(idPostre);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "postre.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "postre.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "postre.error03";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/postres/listado";
    }

    @GetMapping("/modificar/{idPostre}")
    public String modificar(@PathVariable("idPostre") Integer idPostre, Model model, RedirectAttributes redirectAttributes) {
        Optional<Postre> postreOpt = postreService.getPostre(idPostre);
        if (postreOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage("postre.error01", null, Locale.getDefault()));
            return "redirect:/postres/listado";
        }
        model.addAttribute("postre", postreOpt.get());
        model.addAttribute("categorias", categoriaService.getCategorias(false));
        return "/postre/modifica";
    }

    private String regresar(Integer idPostre) {
        return idPostre == null ? "redirect:/postres/listado" : "redirect:/postres/modificar/" + idPostre;
    }
}