package com.robles.pasteleria.repository;

import com.robles.pasteleria.domain.Postre;
import com.robles.pasteleria.domain.ReporteVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostreRepository extends JpaRepository<Postre, Integer> {
    public List<Postre> findByActivoTrueOrderByNombreAsc();

    public List<Postre> findAllByOrderByNombreAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Postre p WHERE p.idPostre = :idPostre")
    public Optional<Postre> findByIdParaActualizar(@Param("idPostre") Integer idPostre);

    public List<Postre> findByCategoriaIdCategoriaAndActivoTrueOrderByNombreAsc(Integer idCategoria);

    @Query(value = "SELECT p FROM Postre p "
            + "WHERE p.existencias > 0 AND p.precio BETWEEN :precioMin AND :precioMax "
            + "ORDER BY p.precio ASC")
    public List<Postre> consultaJPQL(@Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax);

    @Query(nativeQuery = true,
            value = "SELECT p.nombre AS nombre, "
            + "       CAST(SUM(d.cantidad) AS SIGNED) AS unidades, "
            + "       SUM(d.cantidad * d.precio_historico) AS monto "
            + "FROM detalle_pedido d "
            + "JOIN postre p ON p.id_postre = d.id_postre "
            + "JOIN pedido pe ON pe.id_pedido = d.id_pedido "
            + "WHERE pe.estado <> 'Anulado' "
            + "  AND pe.fecha BETWEEN :fechaInicio AND :fechaFin "
            + "GROUP BY p.id_postre, p.nombre "
            + "ORDER BY monto DESC")
    public List<ReporteVenta> reporteVentas(@Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);
}