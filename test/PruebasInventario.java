import com.inventario.excepciones.StockInsuficienteException;
import com.inventario.modelo.*;
import com.inventario.servicio.Inventario;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Pruebas automáticas del sistema (sin librerías externas, solo Java).
 * Verifican que el polimorfismo, las interfaces y las validaciones funcionan.
 * Código de salida 0 = todo correcto; 1 = alguna prueba falló.
 */
public class PruebasInventario {

    private static int ok = 0, fallos = 0;

    public static void main(String[] args) {
        pruebaProductoEsAbstracto();
        pruebaPreciosPolimorficos();
        pruebaDescuentoAlimentoPorCaducar();
        pruebaAlimentoCaducado();
        pruebaLiquidacionRopa();
        pruebaCostosAlmacenamiento();
        pruebaListaPolimorfica();
        pruebaInterfaces();
        pruebaVentaCorrecta();
        pruebaStockInsuficiente();
        pruebaVentaDeCaducado();
        pruebaProductoInexistente();
        pruebaCodigoDuplicado();
        pruebaValidacionesDeConstructor();
        pruebaValorPorCategoria();

        System.out.println("\nResultado: " + ok + " pruebas correctas, " + fallos + " fallidas");
        System.exit(fallos == 0 ? 0 : 1);
    }

    // ----------------------------- pruebas -----------------------------

    static void pruebaProductoEsAbstracto() {
        verificar("Producto es una clase abstracta", Modifier.isAbstract(Producto.class.getModifiers()));
        verificar("Electronico, Alimento y Ropa heredan de Producto",
                Producto.class.isAssignableFrom(Electronico.class)
                        && Producto.class.isAssignableFrom(Alimento.class)
                        && Producto.class.isAssignableFrom(Ropa.class));
    }

    static void pruebaPreciosPolimorficos() {
        // Misma referencia de tipo Producto, distinto resultado según la clase real
        Producto e = new Electronico("E1", "TV", 1000, 1, "LG", 12);
        Producto a = new Alimento("A1", "Pan", 1000, 1, LocalDate.now().plusDays(30), false);
        Producto r = new Ropa("R1", "Camisa", 1000, 1, "M", "Verano");
        cerca("Electrónico: precio + IVA 16%", 1160.0, e.calcularPrecioFinal());
        cerca("Alimento: IVA 0%", 1000.0, a.calcularPrecioFinal());
        cerca("Ropa: precio + IVA 16%", 1160.0, r.calcularPrecioFinal());
    }

    static void pruebaDescuentoAlimentoPorCaducar() {
        Producto a = new Alimento("A2", "Yogurt", 100, 1, LocalDate.now().plusDays(2), true);
        cerca("Alimento por caducar: 30% de descuento", 70.0, a.calcularPrecioFinal());
    }

    static void pruebaAlimentoCaducado() {
        Alimento a = new Alimento("A3", "Queso", 100, 1, LocalDate.now().minusDays(1), true);
        verificar("Alimento con fecha pasada está caducado", a.estaCaducado());
        cerca("Alimento caducado: precio final 0", 0.0, a.calcularPrecioFinal());
    }

    static void pruebaLiquidacionRopa() {
        Ropa r = new Ropa("R2", "Chamarra", 1000, 1, "L", "Invierno");
        r.setEnLiquidacion(true);
        cerca("Ropa en liquidación: 25% off + IVA", 870.0, r.calcularPrecioFinal());
    }

    static void pruebaCostosAlmacenamiento() {
        Producto e = new Electronico("E2", "Cel", 1, 1, "X", 6);
        Producto af = new Alimento("A4", "Leche", 1, 1, LocalDate.now().plusDays(9), true);
        Producto an = new Alimento("A5", "Arroz", 1, 1, LocalDate.now().plusDays(90), false);
        Producto r = new Ropa("R3", "Gorra", 1, 1, "U", "Todo el año");
        cerca("Almacenaje electrónico", 8.50, e.calcularCostoAlmacenamiento());
        cerca("Almacenaje alimento refrigerado", 6.00, af.calcularCostoAlmacenamiento());
        cerca("Almacenaje alimento no refrigerado", 2.00, an.calcularCostoAlmacenamiento());
        cerca("Almacenaje ropa", 1.50, r.calcularCostoAlmacenamiento());
    }

    static void pruebaListaPolimorfica() {
        List<Producto> lista = new ArrayList<>();
        lista.add(new Electronico("E3", "Tablet", 1000, 2, "Apple", 12));            // 1160 x 2
        lista.add(new Alimento("A6", "Cereal", 50, 10, LocalDate.now().plusDays(60), false)); // 50 x 10
        lista.add(new Ropa("R4", "Pantalón", 500, 4, "32", "Otoño"));                // 580 x 4
        double total = 0;
        for (Producto p : lista) total += p.calcularValorInventario();
        cerca("Suma polimórfica del valor de la lista", 2320.0 + 500.0 + 2320.0, total);
    }

    static void pruebaInterfaces() {
        Inventario inv = new Inventario();
        inv.agregarProducto(new Electronico("E4", "Laptop", 1, 1, "HP", 24));
        inv.agregarProducto(new Electronico("E5", "Mouse", 1, 1, "HP", 0));   // sin garantía
        inv.agregarProducto(new Alimento("A7", "Fruta", 1, 1, LocalDate.now().plusDays(5), false));
        inv.agregarProducto(new Ropa("R5", "Calcetas", 1, 1, "U", "Todo el año"));
        verificar("Solo el Alimento es Perecedero", inv.obtenerPerecederos().size() == 1);
        verificar("Solo la Laptop tiene garantía (el Mouse tiene 0 meses)", inv.obtenerConGarantia().size() == 1);
        verificar("Ropa no implementa Perecedero", !(inv.buscarPorCodigo("R5").get() instanceof Perecedero));
    }

    static void pruebaVentaCorrecta() {
        Inventario inv = new Inventario();
        inv.agregarProducto(new Electronico("E6", "Monitor", 1000, 5, "Dell", 12));
        try {
            double total = inv.vender("E6", 2);
            cerca("Venta de 2 monitores = 2 x 1160", 2320.0, total);
            verificar("El stock baja de 5 a 3", inv.buscarPorCodigo("E6").get().getStock() == 3);
        } catch (Exception ex) {
            verificar("La venta correcta no debe lanzar excepción: " + ex, false);
        }
    }

    static void pruebaStockInsuficiente() {
        Inventario inv = new Inventario();
        inv.agregarProducto(new Ropa("R6", "Falda", 300, 2, "S", "Primavera"));
        try {
            inv.vender("R6", 5);
            verificar("Debe lanzar StockInsuficienteException", false);
        } catch (StockInsuficienteException ex) {
            verificar("Stock insuficiente lanza excepción con datos correctos",
                    ex.getDisponible() == 2 && ex.getSolicitado() == 5);
            verificar("El stock no cambia tras una venta fallida", inv.buscarPorCodigo("R6").get().getStock() == 2);
        }
    }

    static void pruebaVentaDeCaducado() {
        Inventario inv = new Inventario();
        inv.agregarProducto(new Alimento("A8", "Jamón", 80, 5, LocalDate.now().minusDays(2), true));
        try {
            inv.vender("A8", 1);
            verificar("Vender caducado debe lanzar IllegalStateException", false);
        } catch (IllegalStateException ex) {
            verificar("No se puede vender un alimento caducado", true);
        } catch (StockInsuficienteException ex) {
            verificar("Excepción incorrecta: " + ex, false);
        }
    }

    static void pruebaProductoInexistente() {
        Inventario inv = new Inventario();
        try {
            inv.vender("NOEXISTE", 1);
            verificar("Debe lanzar NoSuchElementException", false);
        } catch (NoSuchElementException ex) {
            verificar("Producto inexistente lanza NoSuchElementException", true);
        } catch (StockInsuficienteException ex) {
            verificar("Excepción incorrecta: " + ex, false);
        }
    }

    static void pruebaCodigoDuplicado() {
        Inventario inv = new Inventario();
        inv.agregarProducto(new Ropa("R7", "Bufanda", 100, 1, "U", "Invierno"));
        try {
            inv.agregarProducto(new Electronico("R7", "Otro", 1, 1, "X", 1));
            verificar("Código duplicado debe fallar", false);
        } catch (IllegalArgumentException ex) {
            verificar("No se permiten códigos duplicados (aunque sean de otra subclase)", inv.cantidadProductos() == 1);
        }
    }

    static void pruebaValidacionesDeConstructor() {
        verificarLanza("Precio negativo rechazado", () -> new Ropa("R8", "X", -1, 1, "M", "V"));
        verificarLanza("Stock negativo rechazado", () -> new Ropa("R9", "X", 1, -1, "M", "V"));
        verificarLanza("Nombre vacío rechazado", () -> new Electronico("E9", " ", 1, 1, "M", 1));
        verificarLanza("Alimento sin fecha rechazado", () -> new Alimento("A9", "X", 1, 1, null, false));
    }

    static void pruebaValorPorCategoria() {
        Inventario inv = new Inventario();
        inv.agregarProducto(new Electronico("E7", "A", 100, 1, "m", 1));  // 116
        inv.agregarProducto(new Electronico("E8", "B", 100, 2, "m", 1));  // 232
        inv.agregarProducto(new Ropa("R10", "C", 100, 1, "M", "V"));      // 116
        var mapa = inv.valorPorCategoria();
        cerca("Valor de la categoría Electrónico", 348.0, mapa.get("Electrónico"));
        cerca("Valor de la categoría Ropa", 116.0, mapa.get("Ropa"));
        cerca("Valor total = suma de categorías", 464.0, inv.calcularValorTotal());
    }

    // ----------------------------- utilidades -----------------------------

    interface Accion { void ejecutar(); }

    static void verificarLanza(String nombre, Accion a) {
        try { a.ejecutar(); verificar(nombre, false); }
        catch (IllegalArgumentException ex) { verificar(nombre, true); }
    }

    static void cerca(String nombre, double esperado, double real) {
        verificar(nombre + " (esperado " + esperado + ", obtenido " + real + ")", Math.abs(esperado - real) < 0.005);
    }

    static void verificar(String nombre, boolean condicion) {
        if (condicion) { ok++; System.out.println("  [OK]    " + nombre); }
        else { fallos++; System.out.println("  [FALLO] " + nombre); }
    }
}
