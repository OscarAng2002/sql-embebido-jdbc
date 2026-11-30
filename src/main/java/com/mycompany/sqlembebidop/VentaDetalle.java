package com.mycompany.sqlembebidop;

import java.time.LocalDate;

/**
 * Clase modelo para el resultado del JOIN de obtenerVentasPorProyecto.
 * Reúne columnas de tres tablas (ventas, proveedor y pieza), por lo que no
 * corresponde a una sola tabla y no cabe en la clase Venta.
 */
public class VentaDetalle {

    private final LocalDate fecha;  // fecha de la venta (tabla ventas)
    private final String nompro;    // nombre del proveedor (tabla proveedor)
    private final String nompie;    // nombre de la pieza (tabla pieza)
    private final int cantidad;     // cantidad vendida (tabla ventas)

    /**
     * Crea un renglón del resultado del JOIN.
     */
    public VentaDetalle(LocalDate fecha, String nompro, String nompie, int cantidad) {
        this.fecha = fecha;
        this.nompro = nompro;
        this.nompie = nompie;
        this.cantidad = cantidad;
    }

    // Métodos de acceso
    public LocalDate getFecha() { return fecha; }
    public String getNompro() { return nompro; }
    public String getNompie() { return nompie; }
    public int getCantidad() { return cantidad; }

    /**
     * Texto con el que se imprime el renglón: fecha | proveedor | pieza | cantidad.
     */
    @Override
    public String toString() {
        return fecha + " | " + nompro + " | " + nompie + " | " + cantidad;
    }
}