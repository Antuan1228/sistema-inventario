package com.inventario.modelo;

/**
 * SUBCLASE: prenda de vestir.
 *
 * <p>Hereda de Producto. No implementa interfaces adicionales porque la ropa
 * no caduca ni tiene garantía en este sistema.</p>
 */
public class Ropa extends Producto {

    public static final double DESCUENTO_LIQUIDACION = 0.25;

    private final String talla;
    private final String temporada;
    private boolean enLiquidacion;

    public Ropa(String codigo, String nombre, double precioBase, int stock,
                String talla, String temporada) {
        super(codigo, nombre, precioBase, stock);
        this.talla = talla;
        this.temporada = temporada;
        this.enLiquidacion = false;
    }

    @Override
    public String getCategoria() { return "Ropa"; }

    /** IVA 16%; si la prenda está en liquidación de temporada se descuenta 25% antes del IVA. */
    @Override
    public double calcularPrecioFinal() {
        double base = enLiquidacion ? getPrecioBase() * (1 - DESCUENTO_LIQUIDACION) : getPrecioBase();
        return base * (1 + IVA_GENERAL);
    }

    /** Se guarda doblada o colgada, ocupa poco espacio: $1.50 por unidad al mes. */
    @Override
    public double calcularCostoAlmacenamiento() { return 1.50; }

    @Override
    public String obtenerDetalles() {
        return "Talla=" + talla + ", temporada=" + temporada + (enLiquidacion ? ", EN LIQUIDACIÓN" : "");
    }

    public void setEnLiquidacion(boolean enLiquidacion) { this.enLiquidacion = enLiquidacion; }

    public boolean isEnLiquidacion() { return enLiquidacion; }

    public String getTalla() { return talla; }

    public String getTemporada() { return temporada; }
}
