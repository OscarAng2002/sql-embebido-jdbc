package com.mycompany.sqlembebidop;

/**
 * Clase modelo que representa una fila de la tabla proveedor.
 * Solo guarda datos; no contiene lógica de base de datos.
 */
public class Proveedor {

    private String codpro;    // código del proveedor (llave primaria, máximo 3 caracteres)
    private String nompro;    // nombre del proveedor
    private Integer status;   // Integer (y no int) porque la columna admite NULL
    private String ciudad;    // ciudad del proveedor

    /**
     * Crea un proveedor con sus cuatro datos.
     */
    public Proveedor(String codpro, String nompro, Integer status, String ciudad) {
        this.codpro = codpro;
        this.nompro = nompro;
        this.status = status;
        this.ciudad = ciudad;
    }

    // Métodos de acceso (get y set) de cada atributo
    public String getCodpro() { return codpro; }
    public void setCodpro(String codpro) { this.codpro = codpro; }
    public String getNompro() { return nompro; }
    public void setNompro(String nompro) { this.nompro = nompro; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    /**
     * Texto con el que se imprime el proveedor: codigo | nombre | status | ciudad.
     */
    @Override
    public String toString() {
        return codpro + " | " + nompro + " | " + status + " | " + ciudad;
    }
}