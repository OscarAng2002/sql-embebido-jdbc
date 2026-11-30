package com.mycompany.sqlembebidop;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase encargada de abrir la conexión con una base de datos.
 *
 * Recibe por parámetros el nombre del gestor, la cadena de conexión (URL),
 * el usuario y la contraseña. No tiene datos fijos, por lo que la misma clase
 * sirve para Oracle, MySQL y PostgreSQL: lo único que cambia es la URL.
 */
public class ConexionDB {

    // Nombre del gestor; solo se usa para mostrar mensajes en pantalla
    private final String gestor;

    // Cadena de conexión JDBC, por ejemplo jdbc:mysql://localhost:3306/BD2
    private final String url;

    // Credenciales del gestor
    private final String usuario;
    private final String contrasena;

    /**
     * Crea el objeto con los datos necesarios para conectarse.
     *
     * @param gestor     nombre del gestor (MySQL, PostgreSQL u Oracle)
     * @param url        cadena de conexión JDBC
     * @param usuario    usuario del gestor
     * @param contrasena contraseña del usuario
     */
    public ConexionDB(String gestor, String url,
                      String usuario, String contrasena) {
        this.gestor = gestor;
        this.url = url;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    /**
     * Abre una conexión con el gestor.
     * DriverManager elige el driver adecuado según el prefijo de la URL
     * (jdbc:oracle, jdbc:mysql o jdbc:postgresql).
     *
     * @return conexión abierta; quien la reciba debe cerrarla
     * @throws SQLException si falla la conexión (contraseña incorrecta,
     *                      servidor apagado, base inexistente, etc.)
     */
    public Connection conectar() throws SQLException {
        Connection conexion = DriverManager.getConnection(url, usuario, contrasena);
        System.out.println("Conexion exitosa con " + gestor);
        return conexion;
    }

    /**
     * @return nombre del gestor al que apunta esta conexión
     */
    public String getGestor() {
        return gestor;
    }
}