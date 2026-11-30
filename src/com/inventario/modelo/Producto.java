package com.inventario.modelo;

import com.inventario.excepciones.StockInsuficienteException;

/**
 * CLASE ABSTRACTA: modelo base de todos los productos del inventario.
 *
 * <p><b>Herencia:</b> Electronico, Alimento y Ropa extienden (extends) esta clase, por lo que
 * heredan sus atributos (codigo, nombre, precioBase, stock) y sus métodos concretos
 * (agregarStock, retirarStock, etc.) sin tener que reescribirlos.</p>
 *
 * <p><b>Clase abstracta:</b> no se puede instanciar con {@code new Producto(...)}. Declara
 * métodos abstractos que cada subclase está OBLIGADA a implementar a su manera. Eso es
 * lo que hace posible el polimorfismo.</p>
 */
public abstract class Producto {

    /** IVA general en México (16%). Las subclases lo usan según su tipo. */
    public static final double IVA_GENERAL = 0.16;

    // Atributos comunes. Son private (encapsulamiento): se accede con getters.
    private final String codigo;
    private String nombre;
    private double precioBase;   // precio sin impuestos ni descuentos
    private int stock;

    /**
     * Constructor invocado por las subclases con super(...).
     * Valida los datos para que nunca exista un producto en estado inválido.
     */
    protected Producto(String codigo, String nombre, double precioBase, int stock) {
        if (codigo == null || codigo.isBlank())
            throw new IllegalArgumentException("El código no puede estar vacío");
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        if (precioBase < 0)
            throw new IllegalArgumentException("El precio no puede ser negativo");
        if (stock < 0)
            throw new IllegalArgumentException("El stock no puede ser negativo");
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.stock = stock;
    }

    // ------------------------------------------------------------------
    // MÉTODOS ABSTRACTOS: cada subclase define su propia implementación.
    // ------------------------------------------------------------------

    /** Nombre de la categoría ("Electrónico", "Alimento", "Ropa"...). */
    public abstract String getCategoria();

    /** Precio de venta al público por unidad (con impuestos y descuentos propios del tipo). */
    public abstract double calcularPrecioFinal();

    /** Costo mensual de almacenar UNA unidad (cada tipo de producto cuesta distinto). */
    public abstract double calcularCostoAlmacenamiento();

    /** Texto con los datos propios de cada subclase (marca, talla, caducidad...). */
    public abstract String obtenerDetalles();

    // ------------------------------------------------------------------
    // MÉTODOS CONCRETOS: se heredan tal cual en todas las subclases.
    // ------------------------------------------------------------------

    /** Aumenta las existencias. */
    public void agregarStock(int cantidad) {
        if (cantidad <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        stock += cantidad;
    }

    /** Disminuye las existencias; falla si no hay suficientes. */
    public void retirarStock(int cantidad) throws StockInsuficienteException {
        if (cantidad <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        if (cantidad > stock)
            throw new StockInsuficienteException(nombre, stock, cantidad);
        stock -= cantidad;
    }

    /**
     * Valor total en inventario. Es un ejemplo de "método plantilla": está escrito una sola vez
     * aquí, pero llama a calcularPrecioFinal(), que es polimórfico, así que el resultado
     * depende de la subclase real del objeto.
     */
    public double calcularValorInventario() {
        return calcularPrecioFinal() * stock;
    }

    public String getCodigo() { return codigo; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        this.nombre = nombre;
    }

    public double getPrecioBase() { return precioBase; }

    public void setPrecioBase(double precioBase) {
        if (precioBase < 0)
            throw new IllegalArgumentException("El precio no puede ser negativo");
        this.precioBase = precioBase;
    }

    public int getStock() { return stock; }

    @Override
    public String toString() {
        return String.format(java.util.Locale.US,
                "[%s] %-22s %-11s stock=%-4d precio final=$%.2f | %s",
                codigo, nombre, getCategoria(), stock, calcularPrecioFinal(), obtenerDetalles());
    }
}
