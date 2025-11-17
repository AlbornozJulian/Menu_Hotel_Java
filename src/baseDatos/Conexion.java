package baseDatos;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3306/proyectoHotel_BDII";
    private static final String USER = "root";
    private static final String PASS = "45230932";
    //PC: julian03
    //Netbook: 45230932
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
