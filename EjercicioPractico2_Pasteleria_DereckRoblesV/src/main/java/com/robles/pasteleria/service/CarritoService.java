package com.robles.pasteleria.service;

import com.robles.pasteleria.domain.Item;
import com.robles.pasteleria.domain.Pedido;
import com.robles.pasteleria.domain.ResumenCarrito;
import jakarta.servlet.http.HttpSession;
import java.util.List;

public interface CarritoService {
    public List<Item> obtenerCarrito(HttpSession session);

    public void agregarPostre(HttpSession session, Integer idPostre, int cantidad);

    public void actualizarCantidad(HttpSession session, Integer idPostre, int nuevaCantidad);

    public void eliminarItem(HttpSession session, Integer idPostre);

    public void limpiarCarrito(HttpSession session);

    public List<String> refrescarCarrito(HttpSession session);

    public ResumenCarrito calcularResumen(List<Item> carrito);

    public Pedido confirmarPedido(HttpSession session, String username);
}