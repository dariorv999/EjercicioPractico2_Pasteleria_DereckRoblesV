package com.robles.pasteleria.service.impl;

import com.robles.pasteleria.domain.DetallePedido;
import com.robles.pasteleria.domain.EstadoPedido;
import com.robles.pasteleria.domain.Item;
import com.robles.pasteleria.domain.Pedido;
import com.robles.pasteleria.domain.Postre;
import com.robles.pasteleria.domain.ResumenCarrito;
import com.robles.pasteleria.domain.Usuario;
import com.robles.pasteleria.repository.PedidoRepository;
import com.robles.pasteleria.repository.PostreRepository;
import com.robles.pasteleria.repository.UsuarioRepository;
import com.robles.pasteleria.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarritoServiceImpl implements CarritoService {
    private static final String ATTRIBUTE_CARRITO = "carrito";
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final PostreRepository postreRepository;
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    @Value("${pasteleria.iva.porcentaje}")
    private BigDecimal porcentajeIva;

    @Value("${pasteleria.costo.envio}")
    private BigDecimal costoEnvio;

    public CarritoServiceImpl(PostreRepository postreRepository,
            PedidoRepository pedidoRepository,
            UsuarioRepository usuarioRepository) {
        this.postreRepository = postreRepository;
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public List<Item> obtenerCarrito(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<Item> carrito = (List<Item>) session.getAttribute(ATTRIBUTE_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute(ATTRIBUTE_CARRITO, carrito);
        }
        return carrito;
    }

    private void guardarCarrito(HttpSession session, List<Item> carrito) {
        session.setAttribute(ATTRIBUTE_CARRITO, carrito);
    }

    private Optional<Item> buscarItem(List<Item> carrito, Integer idPostre) {
        return carrito.stream()
                .filter(i -> i.getPostre().getIdPostre().equals(idPostre))
                .findFirst();
    }

    private Postre leerPostreDisponible(Integer idPostre) {
        Postre postre = postreRepository.findById(idPostre)
                .orElseThrow(() -> new IllegalArgumentException("El postre solicitado no existe."));
        if (!postre.isActivo()) {
            throw new IllegalStateException("El postre " + postre.getNombre() + " no está disponible.");
        }
        return postre;
    }

    private void validarExistencias(Postre postre, int cantidadSolicitada) {
        if (cantidadSolicitada > postre.getExistencias()) {
            throw new IllegalStateException(String.format(
                    "Existencias insuficientes: sólo hay %d unidad(es) de %s.",
                    postre.getExistencias(), postre.getNombre()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void agregarPostre(HttpSession session, Integer idPostre, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        List<Item> carrito = obtenerCarrito(session);
        Postre postre = leerPostreDisponible(idPostre);
        Optional<Item> itemExistente = buscarItem(carrito, idPostre);

        if (itemExistente.isPresent()) {
            Item item = itemExistente.get();
            int nuevaCantidad = item.getCantidad() + cantidad;
            validarExistencias(postre, nuevaCantidad);
            item.setPostre(postre);
            item.setCantidad(nuevaCantidad);
        } else {
            validarExistencias(postre, cantidad);
            carrito.add(new Item(postre, cantidad));
        }
        guardarCarrito(session, carrito);
    }

    @Override
    @Transactional(readOnly = true)
    public void actualizarCantidad(HttpSession session, Integer idPostre, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(session, idPostre);
            return;
        }
        List<Item> carrito = obtenerCarrito(session);
        Item item = buscarItem(carrito, idPostre)
                .orElseThrow(() -> new IllegalArgumentException("El postre no está en el carrito."));
        Postre postre = leerPostreDisponible(idPostre);
        validarExistencias(postre, nuevaCantidad);
        item.setPostre(postre);
        item.setCantidad(nuevaCantidad);
        guardarCarrito(session, carrito);
    }

    @Override
    public void eliminarItem(HttpSession session, Integer idPostre) {
        List<Item> carrito = obtenerCarrito(session);
        carrito.removeIf(item -> item.getPostre().getIdPostre().equals(idPostre));
        guardarCarrito(session, carrito);
    }

    @Override
    public void limpiarCarrito(HttpSession session) {
        List<Item> carrito = obtenerCarrito(session);
        carrito.clear();
        guardarCarrito(session, carrito);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> refrescarCarrito(HttpSession session) {
        List<String> avisos = new ArrayList<>();
        List<Item> carrito = obtenerCarrito(session);
        Iterator<Item> it = carrito.iterator();
        while (it.hasNext()) {
            Item item = it.next();
            Optional<Postre> postreOpt = postreRepository.findById(item.getPostre().getIdPostre());
            if (postreOpt.isEmpty() || !postreOpt.get().isActivo() || postreOpt.get().getExistencias() == 0) {
                avisos.add(item.getPostre().getNombre() + " ya no está disponible y se quitó del carrito.");
                it.remove();
                continue;
            }
            Postre postre = postreOpt.get();
            item.setPostre(postre);
            if (item.getCantidad() > postre.getExistencias()) {
                avisos.add(String.format("La cantidad de %s se ajustó a %d por existencias.",
                        postre.getNombre(), postre.getExistencias()));
                item.setCantidad(postre.getExistencias());
            }
        }
        guardarCarrito(session, carrito);
        return avisos;
    }

    @Override
    public ResumenCarrito calcularResumen(List<Item> carrito) {
        BigDecimal subtotal = carrito.stream()
                .map(Item::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int unidades = carrito.stream().mapToInt(Item::getCantidad).sum();
        return calcularTotales(subtotal, unidades);
    }

    private ResumenCarrito calcularTotales(BigDecimal subtotal, int unidades) {
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal impuesto = subtotal.multiply(porcentajeIva)
                .divide(CIEN, 2, RoundingMode.HALF_UP);

        BigDecimal envio = unidades > 0 ? costoEnvio.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal total = subtotal.add(impuesto).add(envio);
        return new ResumenCarrito(subtotal, porcentajeIva, impuesto, envio, total, unidades);
    }

    @Override
    @Transactional
    public Pedido confirmarPedido(HttpSession session, String username) {
        List<Item> carrito = obtenerCarrito(session);
        if (carrito.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío.");
        }
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.Activo);

        BigDecimal subtotal = BigDecimal.ZERO;
        int unidades = 0;
        for (Item item : carrito) {
            Postre postre = postreRepository.findByIdParaActualizar(item.getPostre().getIdPostre())
                    .orElseThrow(() -> new IllegalStateException(
                    "El postre " + item.getPostre().getNombre() + " ya no existe."));
            if (!postre.isActivo()) {
                throw new IllegalStateException("El postre " + postre.getNombre() + " ya no está disponible.");
            }
            validarExistencias(postre, item.getCantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setPostre(postre);
            detalle.setPrecioHistorico(postre.getPrecio());
            detalle.setCantidad(item.getCantidad());
            pedido.getDetalles().add(detalle);

            postre.setExistencias(postre.getExistencias() - item.getCantidad());

            subtotal = subtotal.add(detalle.getSubtotal());
            unidades += item.getCantidad();
        }

        ResumenCarrito resumen = calcularTotales(subtotal, unidades);
        pedido.setSubtotal(resumen.getSubtotal());
        pedido.setImpuesto(resumen.getImpuesto());
        pedido.setEnvio(resumen.getEnvio());
        pedido.setTotal(resumen.getTotal());

        return pedidoRepository.save(pedido);
    }
}