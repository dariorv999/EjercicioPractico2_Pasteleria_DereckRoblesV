package com.robles.pasteleria.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    private Postre postre;

    private int cantidad;

    public BigDecimal getSubTotal() {
        return postre.getPrecio().multiply(new BigDecimal(cantidad));
    }
}