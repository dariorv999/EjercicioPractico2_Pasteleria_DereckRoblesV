package com.robles.pasteleria.service;

import com.robles.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Optional;

public interface PedidoService {
    public List<Pedido> getPedidosUsuario(String username);

    public Optional<Pedido> getPedidoUsuario(Integer idPedido, String username);
}