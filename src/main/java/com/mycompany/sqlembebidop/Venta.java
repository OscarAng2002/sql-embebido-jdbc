package com.mycompany.sqlembebidop;

import java.time.LocalDate;

/**
 * Clase modelo que representa una fila de la tabla ventas.
 * La llave primaria de la tabla es compuesta: codpro + codpie + codpj.
 */
public class Venta {

    private final String codpro;    // proveedor (llave foránea hacia proveedor)
    private final String codpie;    // pieza (llave foránea hacia pieza)
    private final String codpj;     // proyecto (llave foránea hacia proyecto)
    private final int cantidad;     // cantidad vendida
    private final LocalDate fecha;  // fecha de la venta

    /**
     * Crea una venta con sus cinco datos.
     */
    public Venta(String codpro, String codpie, String codpj, int cantidad, LocalDate fecha) {
        this.codpro = codpro;
        this.codpie = codpie;
        this.codpj = codpj;
        this.cantidad = cantidad;
        this.fecha = fecha;
    }

    // Métodos de acceso
    public String getCodpro() { return codpro; }
    public String getCodpie() { return codpie; }
    public String getCodpj() { return codpj; }
    public int getCantidad() { return cantidad; }
    public LocalDate getFecha() { return fecha; }

    /**
     * Texto con el que se imprime la venta.
     */
    @Override
    public String toString() {
        return codpro + " | " + codpie + " | " + codpj + " | " + cantidad + " | " + fecha;
    }
}