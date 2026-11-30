package com.mycompany.sqlembebidop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO (Data Access Object) de la tabla pieza.
 *
 * Además del CRUD básico, maneja la integridad referencial: una pieza que
 * aparece en la tabla ventas no se puede eliminar.
 */
public class PiezaDAO {

    // Conexión que usan los métodos de la clase
    private final Connection con;

    /**
     * @param con conexión abierta a la base de datos
     */
    public PiezaDAO(Connection con) {
        this.con = con;
    }

    /**
     * CREATE: inserta una pieza nueva.
     *
     * @param codpie código de la pieza (máximo 3 caracteres)
     * @param nompie nombre (máximo 10 caracteres)
     * @param color  color (máximo 10 caracteres)
     * @param peso   peso; la tabla exige un valor mayor que 0 y hasta 100
     * @param ciudad ciudad (máximo 15 caracteres)
     * @return filas insertadas (1 si todo salió bien)
     * @throws SQLException si el código ya existe o un dato no cumple una restricción
     */
    public int insertarPieza(String codpie, String nompie, String color,
                             double peso, String ciudad) throws SQLException {
        String sql = "INSERT INTO pieza (codpie, nompie, color, peso, ciudad) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codpie);
            ps.setString(2, nompie);
            ps.setString(3, color);
            ps.setDouble(4, peso);
            ps.setString(5, ciudad);
            return ps.executeUpdate();
        }
    }

    /**
     * DELETE: elimina una pieza, con manejo de integridad referencial.
     *
     * La tabla ventas tiene una llave foránea sobre pieza.codpie. Como se creó
     * sin ON DELETE CASCADE, el gestor rechaza borrar una pieza que tenga
     * ventas, y JDBC lo notifica con una SQLException cuyo estado SQL empieza
     * con "23" (violación de integridad). Aquí se captura esa excepción y se
     * reemplaza por un mensaje claro.
     *
     * @param codpie código de la pieza a eliminar
     * @return filas eliminadas (0 si la pieza no existe)
     * @throws SQLException si la pieza tiene ventas asociadas u ocurre otro error
     */
    public int eliminarPieza(String codpie) throws SQLException {
        String sql = "DELETE FROM pieza WHERE codpie = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codpie);
            return ps.executeUpdate();
        } catch (SQLException e) {
            // El estado SQL "23xxx" es común a Oracle, MySQL y PostgreSQL
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new SQLException("No se puede eliminar la pieza " + codpie
                    + ": existen ventas que la referencian (integridad referencial)",
                    e.getSQLState(), e.getErrorCode(), e);
            }
            // Cualquier otro error se informa tal cual
            throw e;
        }
    }
}