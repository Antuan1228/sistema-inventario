package com.inventario.excepciones;

/**
 * Excepción verificada que se lanza cuando se intenta retirar o vender
 * más unidades de las que hay en existencia.
 */
public class StockInsuficienteException extends Exception {

    private final int disponible;
    private final int solicitado;

    public StockInsuficienteException(String nombreProducto, int disponible, int solicitado) {
        super("Stock insuficiente de '" + nombreProducto + "': disponible=" + disponible
                + ", solicitado=" + solicitado);
        this.disponible = disponible;
        this.solicitado = solicitado;
    }

    public int getDisponible() { return disponible; }

    public int getSolicitado() { return solicitado; }
}
