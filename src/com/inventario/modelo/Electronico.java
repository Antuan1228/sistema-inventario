package com.inventario.modelo;

/**
 * SUBCLASE: producto electrónico.
 *
 * <p><b>Herencia:</b> {@code extends Producto} hereda código, nombre, precio y stock.<br>
 * <b>Interfaz:</b> {@code implements Garantizable} añade la capacidad de tener garantía.</p>
 */
public class Electronico extends Producto implements Garantizable {

    private final String marca;
    private final int mesesGarantia;

    public Electronico(String codigo, String nombre, double precioBase, int stock,
                       String marca, int mesesGarantia) {
        super(codigo, nombre, precioBase, stock);   // inicializa la parte heredada
        if (mesesGarantia < 0)
            throw new IllegalArgumentException("La garantía no puede ser negativa");
        this.marca = marca;
        this.mesesGarantia = mesesGarantia;
    }

    @Override
    public String getCategoria() { return "Electrónico"; }

    /** Los electrónicos pagan IVA general (16%) y no tienen descuentos automáticos. */
    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() * (1 + IVA_GENERAL);
    }

    /** Son frágiles y requieren empaque especial: $8.50 por unidad al mes. */
    @Override
    public double calcularCostoAlmacenamiento() { return 8.50; }

    @Override
    public String obtenerDetalles() {
        return "Marca=" + marca + ", garantía=" + mesesGarantia + " meses";
    }

    // Implementación del método de la interfaz Garantizable
    @Override
    public int getMesesGarantia() { return mesesGarantia; }

    public String getMarca() { return marca; }
}
