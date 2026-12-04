package com.robles.pasteleria.controller;

import com.robles.pasteleria.domain.Pedido;
import com.robles.pasteleria.service.PedidoService;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Authentication auth, Model model) {
        var pedidos = pedidoService.getPedidosUsuario(auth.getName());
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        return "/pedido/listado";
    }

    @GetMapping("/ver/{idPedido}")
    public String ver(@PathVariable("idPedido") Integer idPedido, Authentication auth,
            Model model, RedirectAttributes redirectAttributes) {
        Optional<Pedido> pedidoOpt = pedidoService.getPedidoUsuario(idPedido, auth.getName());
        if (pedidoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El pedido no existe o no le pertenece.");
            return "redirect:/pedidos/mis-pedidos";
        }
        model.addAttribute("pedido", pedidoOpt.get());
        return "/pedido/detalle";
    }
}