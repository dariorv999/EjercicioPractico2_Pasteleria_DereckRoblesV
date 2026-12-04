package com.robles.pasteleria.controller;

import com.robles.pasteleria.service.CategoriaPostreService;
import com.robles.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {
    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;

    public ConsultaController(PostreService postreService, CategoriaPostreService categoriaService) {
        this.postreService = postreService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/postres")
    public String listado(Model model) {
        cargarFormularios(model);
        return "/consultas/listado";
    }

    @PostMapping("/postres/derivada")
    public String consultaDerivada(@RequestParam Integer idCategoria, Model model) {
        cargarFormularios(model);
        model.addAttribute("resultadoDerivada", postreService.consultaDerivada(idCategoria));
        model.addAttribute("idCategoria", idCategoria);
        model.addAttribute("consultaActiva", "derivada");
        return "/consultas/listado";
    }

    @PostMapping("/postres/jpql")
    public String consultaJPQL(@RequestParam BigDecimal precioMin,
            @RequestParam BigDecimal precioMax, Model model) {
        cargarFormularios(model);

        if (precioMin.compareTo(precioMax) > 0) {
            BigDecimal temp = precioMin;
            precioMin = precioMax;
            precioMax = temp;
        }
        model.addAttribute("resultadoJPQL", postreService.consultaJPQL(precioMin, precioMax));
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("consultaActiva", "jpql");
        return "/consultas/listado";
    }

    @PostMapping("/reporte")
    public String reporte(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Model model) {
        cargarFormularios(model);
        var reporte = postreService.reporteVentas(fechaInicio, fechaFin);
        model.addAttribute("resultadoReporte", reporte);
        model.addAttribute("totalUnidades", reporte.stream().mapToLong(r -> r.getUnidades()).sum());
        model.addAttribute("totalMonto", reporte.stream().map(r -> r.getMonto()).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("consultaActiva", "reporte");
        return "/consultas/listado";
    }

    @GetMapping("/reporte")
    public String reporte(Model model) {
        cargarFormularios(model);
        model.addAttribute("consultaActiva", "reporte");
        return "/consultas/listado";
    }

    private void cargarFormularios(Model model) {
        model.addAttribute("categorias", categoriaService.getCategorias(true));
    }
}