package com.inventario.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * SUBCLASE: producto alimenticio.
 *
 * <p>Hereda de Producto e implementa la interfaz Perecedero porque los alimentos caducan.</p>
 */
public class Alimento extends Producto implements Perecedero {

    /** Si faltan este número de días o menos, se aplica descuento. */
    public static final int DIAS_PARA_DESCUENTO = 3;
    public static final double DESCUENTO_POR_CADUCAR = 0.30;

    private final LocalDate fechaCaducidad;
    private final boolean requiereRefrigeracion;

    public Alimento(String codigo, String nombre, double precioBase, int stock,
                    LocalDate fechaCaducidad, boolean requiereRefrigeracion) {
        super(codigo, nombre, precioBase, stock);
        if (fechaCaducidad == null)
            throw new IllegalArgumentException("La fecha de caducidad es obligatoria");
        this.fechaCaducidad = fechaCaducidad;
        this.requiereRefrigeracion = requiereRefrigeracion;
    }

    @Override
    public String getCategoria() { return "Alimento"; }

    /**
     * Los alimentos básicos tienen IVA 0%. Si están por caducar (3 días o menos) se rebajan 30%.
     * Si ya caducaron su precio de venta es 0 (no se pueden vender).
     */
    @Override
    public double calcularPrecioFinal() {
        if (estaCaducado()) return 0.0;
        if (diasParaCaducar() <= DIAS_PARA_DESCUENTO)
            return getPrecioBase() * (1 - DESCUENTO_POR_CADUCAR);
        return getPrecioBase();
    }

    /** Almacenar con refrigeración cuesta más: $6.00 vs. $2.00 por unidad al mes. */
    @Override
    public double calcularCostoAlmacenamiento() {
        return requiereRefrigeracion ? 6.00 : 2.00;
    }

    @Override
    public String obtenerDetalles() {
        return "Caduca=" + fechaCaducidad + " (" + diasParaCaducar() + " días)"
                + (requiereRefrigeracion ? ", refrigerado" : "");
    }

    // ----- Implementación de la interfaz Perecedero -----
    @Override
    public LocalDate getFechaCaducidad() { return fechaCaducidad; }

    @Override
    public boolean estaCaducado() { return LocalDate.now().isAfter(fechaCaducidad); }

    @Override
    public long diasParaCaducar() {
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaCaducidad);
    }

    public boolean requiereRefrigeracion() { return requiereRefrigeracion; }
}
