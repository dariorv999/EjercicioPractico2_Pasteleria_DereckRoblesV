package com.robles.pasteleria.repository;

import com.robles.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    @Query("SELECT DISTINCT p FROM Pedido p "
            + "LEFT JOIN FETCH p.detalles d "
            + "WHERE p.usuario.username = :username "
            + "ORDER BY p.fecha DESC")
    List<Pedido> findByUsernameConDetalle(@Param("username") String username);

    @Query("SELECT p FROM Pedido p "
            + "LEFT JOIN FETCH p.usuario u "
            + "LEFT JOIN FETCH p.detalles d "
            + "LEFT JOIN FETCH d.postre "
            + "WHERE p.idPedido = :idPedido AND u.username = :username")
    Optional<Pedido> findByIdPedidoAndUsername(@Param("idPedido") Integer idPedido,
            @Param("username") String username);
}