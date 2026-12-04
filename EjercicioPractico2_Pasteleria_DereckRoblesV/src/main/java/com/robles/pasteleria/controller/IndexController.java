package com.robles.pasteleria.controller;

import com.robles.pasteleria.service.CategoriaPostreService;
import com.robles.pasteleria.service.PostreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {
    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;

    public IndexController(PostreService postreService, CategoriaPostreService categoriaService) {
        this.postreService = postreService;
        this.categoriaService = categoriaService;
    }

    @GetMapping({"/", "/index"})
    public String inicio(Model model) {
        var especialidades = postreService.getPostres(true).stream()
                .filter(p -> p.getExistencias() > 0)
                .limit(4)
                .toList();
        model.addAttribute("especialidades", especialidades);
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "/index";
    }
}