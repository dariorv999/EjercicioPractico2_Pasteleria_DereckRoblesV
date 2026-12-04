package com.robles.pasteleria.service.impl;

import com.robles.pasteleria.domain.Pedido;
import com.robles.pasteleria.repository.PedidoRepository;
import com.robles.pasteleria.service.PedidoService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoServiceImpl implements PedidoService {
    private final PedidoRepository pedidoRepository;

    public PedidoServiceImpl(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> getPedidosUsuario(String username) {
        return pedidoRepository.findByUsernameConDetalle(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pedido> getPedidoUsuario(Integer idPedido, String username) {
        return pedidoRepository.findByIdPedidoAndUsername(idPedido, username);
    }
}