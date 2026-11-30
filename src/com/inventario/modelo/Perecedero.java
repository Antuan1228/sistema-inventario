package com.inventario.modelo;

import java.time.LocalDate;

/**
 * INTERFAZ: contrato para los productos que caducan.
 *
 * Una interfaz define QUÉ debe hacer una clase, pero no CÓMO. Cualquier clase que
 * la implemente (hoy Alimento; mañana podría ser Medicina o Cosmético) está obligada
 * a ofrecer estos métodos. Gracias a esto el código puede tratar a todos los
 * perecederos de forma uniforme, sin importar su clase concreta.
 */
public interface Perecedero {

    /** Fecha límite de consumo del producto. */
    LocalDate getFechaCaducidad();

    /** Indica si el producto ya caducó a la fecha actual. */
    boolean estaCaducado();

    /** Días que faltan para caducar (negativo si ya caducó). */
    long diasParaCaducar();
}
