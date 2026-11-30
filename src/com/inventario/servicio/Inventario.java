package com.inventario.servicio;

import com.inventario.excepciones.StockInsuficienteException;
import com.inventario.modelo.Garantizable;
import com.inventario.modelo.Perecedero;
import com.inventario.modelo.Producto;

import java.util.*;

/**
 * Administra la colección de productos.
 *
 * <p><b>Polimorfismo en acción:</b> esta clase NO sabe si un producto es Electronico, Alimento
 * o Ropa. Solo trabaja con el tipo base {@code Producto} y con las interfaces. Si mañana se
 * agrega una nueva subclase (por ejemplo Juguete), esta clase funciona sin modificarse.</p>
 */
public class Inventario {

    // LinkedHashMap conserva el orden de inserción y permite buscar por código rápidamente.
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    /** Agrega un producto de CUALQUIER subclase. */
    public void agregarProducto(Producto p) {
        if (p == null) throw new IllegalArgumentException("El producto no puede ser nulo");
        if (productos.containsKey(p.getCodigo()))
            throw new IllegalArgumentException("Ya existe un producto con el código " + p.getCodigo());
        productos.put(p.getCodigo(), p);
    }

    public Optional<Producto> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(productos.get(codigo));
    }

    public boolean eliminarProducto(String codigo) {
        return productos.remove(codigo) != null;
    }

    public List<Producto> listarProductos() {
        return Collections.unmodifiableList(new ArrayList<>(productos.values()));
    }

    public int cantidadProductos() { return productos.size(); }

    /** Suma el valor de todos los productos; cada uno calcula su propio precio final (polimorfismo). */
    public double calcularValorTotal() {
        double total = 0;
        for (Producto p : productos.values()) {
            total += p.calcularValorInventario();
        }
        return total;
    }

    /** Costo mensual total de almacenamiento: cada tipo aporta su propia tarifa. */
    public double calcularCostoAlmacenamientoTotal() {
        double total = 0;
        for (Producto p : productos.values()) {
            total += p.calcularCostoAlmacenamiento() * p.getStock();
        }
        return total;
    }

    /** Valor del inventario agrupado por categoría. */
    public Map<String, Double> valorPorCategoria() {
        Map<String, Double> resultado = new TreeMap<>();
        for (Producto p : productos.values()) {
            resultado.merge(p.getCategoria(), p.calcularValorInventario(), Double::sum);
        }
        return resultado;
    }

    /** Usa la INTERFAZ Perecedero: obtiene todo lo que caduca, sin importar la clase. */
    public List<Perecedero> obtenerPerecederos() {
        List<Perecedero> lista = new ArrayList<>();
        for (Producto p : productos.values()) {
            if (p instanceof Perecedero) lista.add((Perecedero) p);
        }
        return lista;
    }

    /** Productos perecederos que ya caducaron. */
    public List<Producto> obtenerCaducados() {
        List<Producto> lista = new ArrayList<>();
        for (Producto p : productos.values()) {
            if (p instanceof Perecedero && ((Perecedero) p).estaCaducado()) lista.add(p);
        }
        return lista;
    }

    /** Productos que incluyen garantía (interfaz Garantizable). */
    public List<Producto> obtenerConGarantia() {
        List<Producto> lista = new ArrayList<>();
        for (Producto p : productos.values()) {
            if (p instanceof Garantizable && ((Garantizable) p).tieneGarantia()) lista.add(p);
        }
        return lista;
    }

    /**
     * Vende unidades de un producto y devuelve el total cobrado.
     *
     * @throws NoSuchElementException     si el código no existe
     * @throws IllegalStateException      si el producto es perecedero y ya caducó
     * @throws StockInsuficienteException si no hay existencias suficientes
     */
    public double vender(String codigo, int cantidad) throws StockInsuficienteException {
        Producto p = buscarPorCodigo(codigo)
                .orElseThrow(() -> new NoSuchElementException("No existe el producto " + codigo));
        if (p instanceof Perecedero && ((Perecedero) p).estaCaducado())
            throw new IllegalStateException("No se puede vender '" + p.getNombre() + "': está caducado");
        p.retirarStock(cantidad);                    // puede lanzar StockInsuficienteException
        return p.calcularPrecioFinal() * cantidad;   // precio calculado polimórficamente
    }

    /** Reporte de texto del inventario completo. */
    public String generarReporte() {
        StringBuilder sb = new StringBuilder();
        for (Producto p : productos.values()) sb.append(p).append('\n');
        sb.append(String.format(Locale.US, "%nValor total del inventario: $%.2f%n", calcularValorTotal()));
        sb.append(String.format(Locale.US, "Costo mensual de almacenamiento: $%.2f%n",
                calcularCostoAlmacenamientoTotal()));
        return sb.toString();
    }
}
