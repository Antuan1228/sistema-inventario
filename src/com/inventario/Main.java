package com.inventario;

import com.inventario.excepciones.StockInsuficienteException;
import com.inventario.modelo.*;
import com.inventario.servicio.Inventario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Programa principal: demuestra el polimorfismo con productos de distintos tipos.
 */
public class Main {

    public static void main(String[] args) {
        Inventario inventario = new Inventario();

        // 1) Se instancian objetos de las SUBCLASES...
        Producto laptop = new Electronico("E001", "Laptop 15\"", 12000.00, 5, "Lenovo", 24);
        Producto audifonos = new Electronico("E002", "Audífonos Bluetooth", 850.00, 20, "Sony", 12);
        Producto leche = new Alimento("A001", "Leche 1L", 24.00, 100, LocalDate.now().plusDays(10), true);
        Producto yogurt = new Alimento("A002", "Yogurt natural", 18.00, 40, LocalDate.now().plusDays(2), true);
        Producto galletas = new Alimento("A003", "Galletas (lote viejo)", 15.00, 12, LocalDate.now().minusDays(5), false);
        Ropa playera = new Ropa("R001", "Playera algodón", 250.00, 60, "M", "Verano");
        Ropa chamarra = new Ropa("R002", "Chamarra invierno", 900.00, 15, "L", "Invierno");
        chamarra.setEnLiquidacion(true);

        // 2) ...y se agregan a la colección usando el tipo BASE (Producto).
        for (Producto p : new Producto[]{laptop, audifonos, leche, yogurt, galletas, playera, chamarra}) {
            inventario.agregarProducto(p);
        }

        titulo("1. POLIMORFISMO: el mismo método, distinto comportamiento según el objeto");
        List<Producto> lista = new ArrayList<>(inventario.listarProductos());
        for (Producto p : lista) {
            // Misma llamada p.calcularPrecioFinal(); Java decide en ejecución qué versión usar.
            System.out.printf(Locale.US, "%-22s (%-11s) base=$%9.2f -> final=$%9.2f | almacenaje/u=$%.2f%n",
                    p.getNombre(), p.getCategoria(), p.getPrecioBase(),
                    p.calcularPrecioFinal(), p.calcularCostoAlmacenamiento());
        }

        titulo("2. REPORTE DEL INVENTARIO (toString + obtenerDetalles polimórficos)");
        System.out.print(inventario.generarReporte());

        titulo("3. VALOR POR CATEGORÍA");
        for (Map.Entry<String, Double> e : inventario.valorPorCategoria().entrySet()) {
            System.out.printf(Locale.US, "%-12s $%,12.2f%n", e.getKey(), e.getValue());
        }

        titulo("4. POLIMORFISMO POR INTERFACES");
        System.out.println("Perecederos (interfaz Perecedero):");
        for (Perecedero per : inventario.obtenerPerecederos()) {
            System.out.println("  - " + ((Producto) per).getNombre() + ": caduca en "
                    + per.diasParaCaducar() + " días" + (per.estaCaducado() ? "  [CADUCADO]" : ""));
        }
        System.out.println("Productos con garantía (interfaz Garantizable):");
        for (Producto p : inventario.obtenerConGarantia()) {
            System.out.println("  - " + p.getNombre() + ": " + ((Garantizable) p).getMesesGarantia() + " meses");
        }

        titulo("5. VENTAS Y MANEJO DE ERRORES");
        intentarVenta(inventario, "E001", 2);     // venta correcta
        intentarVenta(inventario, "A002", 10);    // con descuento por caducar
        intentarVenta(inventario, "E001", 50);    // stock insuficiente
        intentarVenta(inventario, "A003", 1);     // caducado
        intentarVenta(inventario, "X999", 1);     // no existe

        titulo("6. INVENTARIO FINAL");
        System.out.print(inventario.generarReporte());
    }

    private static void intentarVenta(Inventario inv, String codigo, int cantidad) {
        try {
            double total = inv.vender(codigo, cantidad);
            System.out.printf(Locale.US, "OK     venta de %d x %s = $%.2f%n", cantidad, codigo, total);
        } catch (StockInsuficienteException e) {
            System.out.println("ERROR  " + e.getMessage());
        } catch (IllegalStateException | java.util.NoSuchElementException e) {
            System.out.println("ERROR  " + e.getMessage());
        }
    }

    private static void titulo(String t) {
        System.out.println("\n=== " + t + " ===");
    }
}
