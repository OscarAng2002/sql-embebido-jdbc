package com.mycompany.sqlembebidop;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Clase principal: menú que demuestra que el MISMO código Java realiza el CRUD
 * en MySQL, PostgreSQL y Oracle, cambiando únicamente la cadena de conexión.
 *
 * Esta clase no contiene SQL: pide los datos por teclado y llama a los métodos
 * de las clases DAO. Flujo de menús: gestor -> tabla -> acción.
 */
public class SQLembebidoP {

    // ÚNICO lugar donde cambia algo entre gestores: la cadena de conexión.
    // Antes de ejecutar, cambia usuario y contraseña por los de tu instalación.
    static final ConexionDB MYSQL = new ConexionDB("MySQL",
        "jdbc:mysql://localhost:3306/BD2?serverTimezone=UTC", "root", "tu_clave");
    static final ConexionDB POSTGRESQL = new ConexionDB("PostgreSQL",
        "jdbc:postgresql://localhost:5432/clase", "postgres", "tu_clave");
    static final ConexionDB ORACLE = new ConexionDB("Oracle",
        "jdbc:oracle:thin:@//localhost:1521/freepdb1", "SYSTEM", "tu_clave");

    // Lector de teclado compartido por todos los menús
    static final Scanner SC = new Scanner(System.in);

    /**
     * Operación que puede lanzar SQLException. Permite pasar una operación
     * como parámetro a correr().
     */
    interface Accion {
        void ejecutar() throws SQLException;
    }

    /**
     * Ejecuta una operación y, si la base de datos devuelve un error, lo
     * muestra sin cerrar el programa.
     */
    static void correr(Accion accion) {
        try {
            accion.ejecutar();
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ===================== MENÚ 1: GESTOR =====================

    /**
     * Punto de entrada. Muestra el menú de gestores hasta que se elija salir.
     */
    public static void main(String[] args) {
        String opcion;
        do {
            System.out.println("\n===== PRUEBA MULTI-GESTOR (CRUD) =====");
            System.out.println("1. Servidor MySQL");
            System.out.println("2. Servidor PostgreSQL");
            System.out.println("3. Servidor Oracle");
            System.out.println("0. Salir");
            opcion = leer("Opcion: ");

            switch (opcion) {
                case "1": trabajarCon(MYSQL); break;
                case "2": trabajarCon(POSTGRESQL); break;
                case "3": trabajarCon(ORACLE); break;
                case "0": System.out.println("Fin del programa"); break;
                default: System.out.println("Opcion no valida");
            }
        } while (!opcion.equals("0"));
    }

    // ===================== MENÚ 2: TABLA =====================

    /**
     * Abre la conexión con el gestor elegido y muestra el menú de tablas.
     * Es el MISMO código para los tres gestores: solo cambia el ConexionDB
     * que recibe. La conexión se cierra sola al salir (try-with-resources).
     *
     * @param c datos de conexión del gestor elegido
     */
    static void trabajarCon(ConexionDB c) {
        try (Connection con = c.conectar()) {

            // Cada DAO recibe la conexión y no sabe de qué gestor es
            ProveedorDAO pdao = new ProveedorDAO(con);
            PiezaDAO zdao = new PiezaDAO(con);
            VentasDAO vdao = new VentasDAO(con);

            String op;
            do {
                System.out.println("\n----- " + c.getGestor() + ": elige una tabla -----");
                System.out.println("1. Proveedores");
                System.out.println("2. Piezas");
                System.out.println("3. Ventas");
                System.out.println("4. Proyectos");
                System.out.println("0. Volver y cambiar de gestor");
                op = leer("Opcion: ");

                switch (op) {
                    case "1": menuProveedores(pdao); break;
                    case "2": menuPiezas(zdao); break;
                    case "3": menuVentas(vdao); break;
                    case "4": menuProyectos(vdao); break;
                    case "0": break;
                    default: System.out.println("Opcion no valida");
                }
            } while (!op.equals("0"));

        } catch (SQLException e) {
            System.out.println("No se pudo conectar con " + c.getGestor() + ": " + e.getMessage());
        }
    }

    // ===================== MENÚ 3: ACCIONES POR TABLA =====================

    /** Menú de acciones sobre la tabla proveedor. */
    static void menuProveedores(ProveedorDAO pdao) {
        String op;
        do {
            System.out.println("\n--- PROVEEDORES ---");
            System.out.println("1. Insertar proveedor        (CREATE)");
            System.out.println("2. Listar proveedores        (READ)");
            System.out.println("3. Buscar proveedor          (READ)");
            System.out.println("4. Actualizar status         (UPDATE)");
            System.out.println("5. Eliminar proveedor        (DELETE)");
            System.out.println("0. Volver");
            op = leer("Opcion: ");

            switch (op) {
                case "1": correr(() -> insertarProveedor(pdao)); break;
                case "2": correr(() -> listarProveedores(pdao)); break;
                case "3": correr(() -> buscarProveedor(pdao)); break;
                case "4": correr(() -> actualizarStatus(pdao)); break;
                case "5": correr(() -> eliminarProveedor(pdao)); break;
                case "0": break;
                default: System.out.println("Opcion no valida");
            }
        } while (!op.equals("0"));
    }

    /** Menú de acciones sobre la tabla pieza. */
    static void menuPiezas(PiezaDAO zdao) {
        String op;
        do {
            System.out.println("\n--- PIEZAS ---");
            System.out.println("1. Insertar pieza            (CREATE)");
            System.out.println("2. Eliminar pieza            (DELETE, con integridad referencial)");
            System.out.println("0. Volver");
            op = leer("Opcion: ");

            switch (op) {
                case "1": correr(() -> insertarPieza(zdao)); break;
                case "2": correr(() -> eliminarPieza(zdao)); break;
                case "0": break;
                default: System.out.println("Opcion no valida");
            }
        } while (!op.equals("0"));
    }

    /** Menú de acciones sobre la tabla ventas (la tabla transaccional). */
    static void menuVentas(VentasDAO vdao) {
        String op;
        do {
            System.out.println("\n--- VENTAS ---");
            System.out.println("1. Registrar ventas          (TRANSACCION: commit / rollback)");
            System.out.println("2. Listar todas las ventas   (READ)");
            System.out.println("3. Eliminar una venta        (DELETE)");
            System.out.println("0. Volver");
            op = leer("Opcion: ");

            switch (op) {
                case "1": correr(() -> registrarVentas(vdao)); break;
                case "2": correr(() -> listarVentas(vdao)); break;
                case "3": correr(() -> eliminarVenta(vdao)); break;
                case "0": break;
                default: System.out.println("Opcion no valida");
            }
        } while (!op.equals("0"));
    }

    /**
     * Menú de acciones sobre proyectos. No existe un DAO propio para esta tabla:
     * la consulta con JOIN vive en VentasDAO porque filtra las ventas por proyecto.
     */
    static void menuProyectos(VentasDAO vdao) {
        String op;
        do {
            System.out.println("\n--- PROYECTOS ---");
            System.out.println("1. Consultar ventas de un proyecto   (READ con JOIN)");
            System.out.println("0. Volver");
            op = leer("Opcion: ");

            switch (op) {
                case "1": correr(() -> ventasPorProyecto(vdao)); break;
                case "0": break;
                default: System.out.println("Opcion no valida");
            }
        } while (!op.equals("0"));
    }

    // ===================== OPERACIONES =====================

    /** CREATE: pide los datos de un proveedor y lo inserta. */
    static void insertarProveedor(ProveedorDAO pdao) throws SQLException {
        String cod = leer("Codigo (max 3 caracteres): ");
        String nom = leer("Nombre (max 30): ");
        Integer status = leerEnteroOpcional("Status del 1 al 10 (Enter = vacio): ");
        String ciudad = leer("Ciudad (max 15): ");
        int filas = pdao.insertarProveedor(new Proveedor(cod, nom, status, ciudad));
        System.out.println("Filas insertadas: " + filas);
    }

    /** READ: muestra todos los proveedores. */
    static void listarProveedores(ProveedorDAO pdao) throws SQLException {
        List<Proveedor> lista = pdao.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay proveedores registrados");
        }
        for (Proveedor p : lista) {
            System.out.println("  " + p);
        }
    }

    /** READ: busca un proveedor por su código. */
    static void buscarProveedor(ProveedorDAO pdao) throws SQLException {
        String cod = leer("Codigo del proveedor: ");
        Proveedor p = pdao.buscar(cod);
        System.out.println(p == null ? "No existe un proveedor con ese codigo" : "  " + p);
    }

    /** UPDATE: cambia el status de un proveedor. */
    static void actualizarStatus(ProveedorDAO pdao) throws SQLException {
        String cod = leer("Codigo del proveedor: ");
        int nuevo = leerEntero("Nuevo status (1 a 10): ");
        int filas = pdao.actualizarStatusProveedor(cod, nuevo);
        System.out.println(filas == 0 ? "No existe un proveedor con ese codigo"
                                      : "Filas actualizadas: " + filas);
    }

    /** DELETE: elimina un proveedor. */
    static void eliminarProveedor(ProveedorDAO pdao) throws SQLException {
        String cod = leer("Codigo del proveedor a eliminar: ");
        int filas = pdao.eliminar(cod);
        System.out.println(filas == 0 ? "No existe un proveedor con ese codigo"
                                      : "Proveedor eliminado");
    }

    /** CREATE: pide los datos de una pieza y la inserta. */
    static void insertarPieza(PiezaDAO zdao) throws SQLException {
        String cod = leer("Codigo de pieza (max 3 caracteres): ");
        String nom = leer("Nombre (max 10): ");
        String color = leer("Color (max 10): ");
        double peso = leerDecimal("Peso (mayor que 0 y hasta 100): ");
        String ciudad = leer("Ciudad (max 15): ");
        int filas = zdao.insertarPieza(cod, nom, color, peso, ciudad);
        System.out.println("Filas insertadas: " + filas);
    }

    /** DELETE: elimina una pieza; si tiene ventas, el DAO lanza un error de integridad. */
    static void eliminarPieza(PiezaDAO zdao) throws SQLException {
        String cod = leer("Codigo de la pieza a eliminar: ");
        int filas = zdao.eliminarPieza(cod);
        System.out.println(filas == 0 ? "No existe una pieza con ese codigo"
                                      : "Pieza eliminada");
    }

    /**
     * TRANSACCIÓN: pide varias ventas y las registra como una sola unidad.
     * Si alguna es inválida (por ejemplo un proyecto inexistente), el DAO hace
     * rollback y no se guarda ninguna; si todas son válidas, hace commit.
     */
    static void registrarVentas(VentasDAO vdao) {
        int n = leerEntero("Cuantas ventas quieres registrar en la transaccion? ");
        if (n <= 0) {
            System.out.println("No se registro nada");
            return;
        }
        // Se capturan todas las ventas antes de enviarlas a la base de datos
        List<Venta> lote = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            System.out.println("Venta " + i + ":");
            String codpro = leer("  Codigo de proveedor: ");
            String codpie = leer("  Codigo de pieza: ");
            String codpj = leer("  Codigo de proyecto: ");
            int cantidad = leerEntero("  Cantidad: ");
            lote.add(new Venta(codpro, codpie, codpj, cantidad, LocalDate.now()));
        }
        try {
            vdao.registrarVentas(lote);
            System.out.println("COMMIT: se guardaron " + n + " venta(s)");
        } catch (SQLException e) {
            System.out.println("ROLLBACK: no se guardo ninguna venta. Motivo: " + e.getMessage());
        }
    }

    /** READ: muestra todas las ventas. */
    static void listarVentas(VentasDAO vdao) throws SQLException {
        List<Venta> lista = vdao.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay ventas registradas");
        }
        for (Venta v : lista) {
            System.out.println("  " + v);
        }
    }

    /** DELETE: elimina una venta, identificada por sus tres códigos. */
    static void eliminarVenta(VentasDAO vdao) throws SQLException {
        String codpro = leer("Codigo de proveedor: ");
        String codpie = leer("Codigo de pieza: ");
        String codpj = leer("Codigo de proyecto: ");
        int filas = vdao.eliminarVenta(codpro, codpie, codpj);
        System.out.println(filas == 0 ? "No existe esa venta" : "Venta eliminada");
    }

    /** READ con JOIN: muestra las ventas de un proyecto con proveedor y pieza. */
    static void ventasPorProyecto(VentasDAO vdao) throws SQLException {
        String codpj = leer("Codigo del proyecto: ");
        List<VentaDetalle> lista = vdao.obtenerVentasPorProyecto(codpj);
        if (lista.isEmpty()) {
            System.out.println("Ese proyecto no tiene ventas (o no existe)");
        }
        for (VentaDetalle d : lista) {
            System.out.println("  " + d);
        }
    }

    // ===================== LECTURA POR TECLADO =====================

    /**
     * Muestra un mensaje y lee una línea. Si ya no hay entrada disponible,
     * termina el programa.
     */
    static String leer(String mensaje) {
        System.out.print(mensaje);
        if (!SC.hasNextLine()) {
            System.out.println("\nNo hay entrada disponible. Fin del programa");
            System.exit(0);
        }
        return SC.nextLine().trim();
    }

    /** Lee un número entero; repite la pregunta hasta que el dato sea válido. */
    static int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leer(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero entero valido");
            }
        }
    }

    /** Lee un entero opcional: si el usuario solo presiona Enter, devuelve null. */
    static Integer leerEnteroOpcional(String mensaje) {
        while (true) {
            String texto = leer(mensaje);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero entero valido o deja vacio");
            }
        }
    }

    /** Lee un número decimal (acepta coma o punto); repite hasta que sea válido. */
    static double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leer(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero valido");
            }
        }
    }
}