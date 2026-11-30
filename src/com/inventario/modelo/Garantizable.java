package com.inventario.modelo;

/**
 * INTERFAZ: contrato para los productos que incluyen garantía del fabricante.
 *
 * Es independiente de la jerarquía de Producto: en Java una clase solo puede
 * heredar de UNA clase, pero puede implementar VARIAS interfaces. Por eso las
 * capacidades opcionales (caducar, tener garantía) se modelan como interfaces.
 */
public interface Garantizable {

    /** Duración de la garantía en meses. */
    int getMesesGarantia();

    /** Método default: comportamiento por omisión que las clases heredan gratis. */
    default boolean tieneGarantia() {
        return getMesesGarantia() > 0;
    }
}
