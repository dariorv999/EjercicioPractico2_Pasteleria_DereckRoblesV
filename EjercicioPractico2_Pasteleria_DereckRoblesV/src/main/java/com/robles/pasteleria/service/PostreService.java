package com.robles.pasteleria.service;

import com.robles.pasteleria.domain.Postre;
import com.robles.pasteleria.domain.ReporteVenta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PostreService {
    public List<Postre> getPostres(boolean activo);

    public Optional<Postre> getPostre(Integer idPostre);

    public void save(Postre postre);

    public void delete(Integer idPostre);

    public List<Postre> consultaDerivada(Integer idCategoria);

    public List<Postre> consultaJPQL(BigDecimal precioMin, BigDecimal precioMax);

    public List<ReporteVenta> reporteVentas(LocalDate fechaInicio, LocalDate fechaFin);
}