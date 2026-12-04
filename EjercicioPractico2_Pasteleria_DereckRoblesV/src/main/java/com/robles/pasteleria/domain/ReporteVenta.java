package com.robles.pasteleria.domain;

import java.math.BigDecimal;

public interface ReporteVenta {
    String getNombre();

    Long getUnidades();

    BigDecimal getMonto();
}