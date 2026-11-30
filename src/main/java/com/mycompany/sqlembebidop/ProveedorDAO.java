package com.mycompany.sqlembebidop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la tabla proveedor.
 *
 * Concentra todo el SQL de esta tabla. Todas las sentencias usan
 * PreparedStatement con marcadores "?", lo que evita la inyección SQL.
 * Recibe una Connection ya abierta, por lo que funciona igual con MySQL,
 * PostgreSQL y Oracle. Quien lo usa se encarga de cerrar la conexión.
 */
public class ProveedorDAO {

    // Conexión que usan todos los métodos de la clase
    private final Connection con;

    /**
     * @param con conexión abierta a la base de datos
     */
    public ProveedorDAO(Connection con) {
        this.con = con;
    }

    /**
     * CREATE: inserta un proveedor nuevo.
     *
     * @param p proveedor a guardar
     * @return número de filas insertadas (1 si todo salió bien)
     * @throws SQLException si el código ya existe, un dato no cumple una
     *                      restricción (por ejemplo status fuera de 1 a 10) o falla la conexión
     */
    public int insertarProveedor(Proveedor p) throws SQLException {
        String sql = "INSERT INTO proveedor (codpro, nompro, status, ciudad) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            // Los valores se asignan por posición; el primer ? es el 1
            ps.setString(1, p.getCodpro());
            ps.setString(2, p.getNompro());
            // status admite NULL; setInt no acepta null, por eso se usa setNull
            if (p.getStatus() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, p.getStatus());
            }
            ps.setString(4, p.getCiudad());
            return ps.executeUpdate();
        }
    }

    /**
     * READ (uno): busca un proveedor por su código.
     *
     * @param codpro código del proveedor
     * @return el proveedor, o null si no existe
     * @throws SQLException si falla la consulta
     */
    public Proveedor buscar(String codpro) throws SQLException {
        String sql = "SELECT codpro, nompro, status, ciudad FROM proveedor WHERE codpro = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codpro);
            try (ResultSet rs = ps.executeQuery()) {
                // codpro es llave primaria: hay a lo más una fila, por eso if y no while
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;   // no existe
            }
        }
    }

    /**
     * READ (todos): devuelve todos los proveedores ordenados por código.
     * Se usa ORDER BY porque sin él cada gestor puede devolver las filas
     * en un orden distinto.
     *
     * @return lista de proveedores (vacía si no hay ninguno)
     * @throws SQLException si falla la consulta
     */
    public List<Proveedor> listar() throws SQLException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT codpro, nompro, status, ciudad FROM proveedor ORDER BY codpro";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // next() avanza fila por fila y devuelve false al terminar
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * UPDATE: cambia únicamente el status de un proveedor.
     *
     * @param codpro      código del proveedor a modificar
     * @param nuevoStatus nuevo valor (la tabla exige un valor entre 1 y 10)
     * @return filas modificadas (0 si el proveedor no existe)
     * @throws SQLException si el valor no cumple la restricción o falla la conexión
     */
    public int actualizarStatusProveedor(String codpro, int nuevoStatus) throws SQLException {
        String sql = "UPDATE proveedor SET status = ? WHERE codpro = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nuevoStatus);
            ps.setString(2, codpro);
            return ps.executeUpdate();
        }
    }

    /**
     * DELETE: elimina un proveedor por su código.
     * Si el proveedor tiene ventas, la llave foránea de la tabla ventas
     * rechaza el borrado y se lanza una SQLException.
     *
     * @param codpro código del proveedor a eliminar
     * @return filas eliminadas (0 si no existe)
     * @throws SQLException si el proveedor tiene ventas o falla la conexión
     */
    public int eliminar(String codpro) throws SQLException {
        String sql = "DELETE FROM proveedor WHERE codpro = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codpro);
            return ps.executeUpdate();
        }
    }

    /**
     * Convierte la fila actual del ResultSet en un objeto Proveedor.
     * Evita repetir este código en buscar() y listar().
     */
    private Proveedor mapear(ResultSet rs) throws SQLException {
        // getInt devuelve 0 cuando la columna es NULL; wasNull() permite distinguirlo
        int status = rs.getInt("status");
        Integer statusFinal = rs.wasNull() ? null : status;
        return new Proveedor(rs.getString("codpro"), rs.getString("nompro"),
                             statusFinal, rs.getString("ciudad"));
    }
}