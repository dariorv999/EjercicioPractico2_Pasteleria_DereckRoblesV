package com.robles.pasteleria.controller;

import com.robles.pasteleria.domain.Item;
import com.robles.pasteleria.domain.Pedido;
import com.robles.pasteleria.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CarritoController {
    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping("/listado")
    public String listado(HttpSession session, Model model) {
        List<String> avisos = carritoService.refrescarCarrito(session);
        if (!avisos.isEmpty()) {
            model.addAttribute("avisos", avisos);
        }
        List<Item> carrito = carritoService.obtenerCarrito(session);
        model.addAttribute("carritoItems", carrito);
        model.addAttribute("resumen", carritoService.calcularResumen(carrito));
        return "/carrito/listado";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idPostre,
            @RequestParam(defaultValue = "1") int cantidad,
            @RequestParam(required = false) Integer idCategoria,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            carritoService.agregarPostre(session, idPostre, cantidad);
            redirectAttributes.addFlashAttribute("todoOk", "Postre agregado al carrito.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return idCategoria == null ? "redirect:/postres/catalogo"
                : "redirect:/postres/catalogo?idCategoria=" + idCategoria;
    }

    @PostMapping("/actualizar")
    public String actualizarCantidad(@RequestParam Integer idPostre,
            @RequestParam int cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            carritoService.actualizarCantidad(session, idPostre, cantidad);
            redirectAttributes.addFlashAttribute("todoOk", "Cantidad actualizada.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/listado";
    }

    @PostMapping("/eliminar/{idPostre}")
    public String eliminarItem(@PathVariable("idPostre") Integer idPostre,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        carritoService.eliminarItem(session, idPostre);
        redirectAttributes.addFlashAttribute("todoOk", "Postre eliminado del carrito.");
        return "redirect:/carrito/listado";
    }

    @PostMapping("/confirmar")
    public String confirmar(HttpSession session, Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            Pedido pedido = carritoService.confirmarPedido(session, auth.getName());

            carritoService.limpiarCarrito(session);

            redirectAttributes.addFlashAttribute("todoOk", "Pedido #" + pedido.getIdPedido() + " registrado con éxito.");
            redirectAttributes.addFlashAttribute("nuevo", true);
            return "redirect:/pedidos/ver/" + pedido.getIdPedido();
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo confirmar el pedido: " + e.getMessage());
            return "redirect:/carrito/listado";
        }
    }
}