package com.robles.pasteleria.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumenCarrito implements Serializable {
    private static final long serialVersionUID = 1L;

    private BigDecimal subtotal;
    private BigDecimal porcentajeIva;
    private BigDecimal impuesto;
    private BigDecimal envio;
    private BigDecimal total;
    private int unidades;
}