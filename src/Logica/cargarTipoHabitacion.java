package Logica;

import Entidades.TipoHabitacion;
import baseDatos.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class cargarTipoHabitacion {
    private final List<TipoHabitacion> listaTipos = new ArrayList<>();

    public void cargarDesdeBD() {
        listaTipos.clear();
        String sql = "SELECT * FROM TIPOS_HABITACIONES";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                TipoHabitacion t = new TipoHabitacion(
                        rs.getInt("idTIPO"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getDouble("precio")
                );
                listaTipos.add(t);
            }
            System.out.println("Tipos de habitaciones cargados: " + listaTipos.size());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar tipos de habitación: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public int insertarTipo(String nombre, String descripcion, double precio) {
        String sql = "INSERT INTO TIPOS_HABITACIONES (nombre, descripcion, precio) VALUES (?, ?, ?)";
        int idGenerado = -1;
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, precio);
            ps.executeUpdate();
            // Obtener el ID generado por MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    idGenerado = rs.getInt(1);
                }
            }
            JOptionPane.showMessageDialog(null, "Tipo de habitación agregado correctamente.");
            cargarDesdeBD(); // refrescar la lista
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al insertar tipo de habitación: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return idGenerado;
    }

    // Actualiza un tipo de habitación en la BD
    public void actualizarTipoHabitacionBD(TipoHabitacion t) {
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement("UPDATE TIPOS_HABITACIONES SET nombre=?, descripcion=?, precio=? WHERE idTIPO=?")) {
            ps.setString(1, t.getNombre());
            ps.setString(2, t.getDescripcion());
            ps.setDouble(3, t.getPrecio());
            ps.setInt(4, t.getIdTipo());
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar tipo de habitación: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Busca por el tipo de la habitacion
    public TipoHabitacion buscarPorNombre(String nombre) {
        for (TipoHabitacion t : listaTipos) {
            if (t.getNombre().equalsIgnoreCase(nombre)) {
                return t;
            }
        }
        return null;
    }

    public List<TipoHabitacion> getListaTipos() {
        return listaTipos;
    }
}
