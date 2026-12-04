package com.robles.pasteleria.domain;

public enum EstadoPedido {
    Activo("Activo"),
    Pagado("Pagado"),
    Anulado("Anulado");

    private final String valorBD;

    EstadoPedido(String valorBD) {
        this.valorBD = valorBD;
    }

    public String getValorBD() {
        return valorBD;
    }
}