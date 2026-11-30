package com.mycompany.sqlembebidop;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la tabla ventas, que es la tabla transaccional.
 *
 * Incluye la consulta con JOIN y el registro de varias ventas dentro de una
 * transacción (commit y rollback).
 */
public class VentasDAO {

    // Sentencia de inserción; se reutiliza en registrarVentas
    private static final String SQL_INSERT =
        "INSERT INTO ventas (codpro, codpie, codpj, cantidad, fecha) VALUES (?, ?, ?, ?, ?)";

    // Conexión que usan los métodos de la clase
    private final Connection con;

    /**
     * @param con conexión abierta a la base de datos
     */
    public VentasDAO(Connection con) {
        this.con = con;
    }

    /**
     * READ con JOIN: obtiene las ventas de un proyecto, con el nombre del
     * proveedor y el de la pieza. Une tres tablas: ventas, proveedor y pieza.
     *
     * @param codpj código del proyecto
     * @return lista de ventas del proyecto (vacía si no tiene o no existe)
     * @throws SQLException si falla la consulta
     */
    public List<VentaDetalle> obtenerVentasPorProyecto(String codpj) throws SQLException {
        List<VentaDetalle> lista = new ArrayList<>();
        String sql = "SELECT v.fecha, p.nompro, pz.nompie, v.cantidad "
                   + "FROM ventas v "
                   + "JOIN proveedor p ON v.codpro = p.codpro "
                   + "JOIN pieza pz ON v.codpie = pz.codpie "
                   + "WHERE v.codpj = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codpj);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // La fecha puede venir nula; se convierte a LocalDate solo si existe
                    Date f = rs.getDate("fecha");
                    lista.add(new VentaDetalle(
                        f == null ? null : f.toLocalDate(),
                        rs.getString("nompro"),
                        rs.getString("nompie"),
                        rs.getInt("cantidad")));
                }
            }
        }
        return lista;
    }

    /**
     * CREATE transaccional: registra varias ventas como una sola unidad.
     * O se guardan todas o no se guarda ninguna:
     *  - Si todas se insertan bien, se confirma con commit().
     *  - Si alguna falla (por ejemplo una llave foránea inexistente), se deshace
     *    todo con rollback() y se vuelve a lanzar la excepción.
     *
     * @param ventas lista de ventas a registrar
     * @throws SQLException si alguna venta no se pudo insertar (ya se hizo rollback)
     */
    public void registrarVentas(List<Venta> ventas) throws SQLException {
        // Se guarda el modo original para restaurarlo al terminar
        boolean autoCommitOriginal = con.getAutoCommit();
        con.setAutoCommit(false);                       // inicia la transacción
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            for (Venta v : ventas) {
                ps.setString(1, v.getCodpro());
                ps.setString(2, v.getCodpie());
                ps.setString(3, v.getCodpj());
                ps.setInt(4, v.getCantidad());
                ps.setDate(5, Date.valueOf(v.getFecha()));
                ps.executeUpdate();
            }
            con.commit();                               // todo bien: confirma los cambios
        } catch (SQLException e) {
            con.rollback();                             // algo falló: deshace todo
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);      // restaura el modo original
        }
    }

    /**
     * READ (todas): devuelve todas las ventas ordenadas por su llave primaria.
     *
     * @return lista de ventas (vacía si no hay ninguna)
     * @throws SQLException si falla la consulta
     */
    public List<Venta> listar() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT codpro, codpie, codpj, cantidad, fecha FROM ventas "
                   + "ORDER BY codpro, codpie, codpj";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date f = rs.getDate("fecha");
                lista.add(new Venta(rs.getString("codpro"), rs.getString("codpie"),
                                    rs.getString("codpj"), rs.getInt("cantidad"),
                                    f == null ? null : f.toLocalDate()));
            }
        }
        return lista;
    }

    /**
     * DELETE: elimina una venta. Como la llave primaria es compuesta, la venta
     * se identifica con los tres códigos a la vez.
     *
     * @param codpro código del proveedor
     * @param codpie código de la pieza
     * @param codpj  código del proyecto
     * @return filas eliminadas (0 si la venta no existe)
     * @throws SQLException si falla la sentencia
     */
    public int eliminarVenta(String codpro, String codpie, String codpj) throws SQLException {
        String sql = "DELETE FROM ventas WHERE codpro = ? AND codpie = ? AND codpj = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codpro);
            ps.setString(2, codpie);
            ps.setString(3, codpj);
            return ps.executeUpdate();
        }
    }
}