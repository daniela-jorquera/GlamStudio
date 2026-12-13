package cl.duoc.glamstudio.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexionBD {
// conexion a BD
    private static final String URL = "jdbc:mysql://localhost:3306/glamstudio";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";


    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }


    public static void cerrar(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
