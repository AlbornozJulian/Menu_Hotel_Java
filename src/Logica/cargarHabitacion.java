package Logica;

import Entidades.Habitaciones;
import baseDatos.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class cargarHabitacion {
    private final List<Habitaciones> listaHabitaciones = new ArrayList<>();

    // Cargar habitaciones desde la BD
    public void cargarDesdeBD() {
        listaHabitaciones.clear();
        String sql = "SELECT * FROM HABITACIONES";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                Habitaciones h = new Habitaciones(
                    rs.getInt("idHABITACION"),
                    rs.getInt("numero"),
                    rs.getString("estado"),
                    rs.getInt("TIPO_id")
                );
                listaHabitaciones.add(h);
            }
            System.out.println("Habitaciones cargadas: " + listaHabitaciones.size());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar habitaciones: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Verifica si existe una habitación con el mismo número
    public boolean existeHabitacionNumero(int numero) {
        return listaHabitaciones.stream().anyMatch(h -> h.getNumero() == numero);
    }

    public void insertarHabitacion(int numero, String estado, int tipoId) {
        String sql = "INSERT INTO HABITACIONES (numero, estado, TIPO_id) VALUES (?, ?, ?)";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numero);
            ps.setString(2, estado);
            ps.setInt(3, tipoId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Habitación agregada correctamente.");
            cargarDesdeBD();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al insertar habitación: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Actualiza un habitacion en la BD
    public void actualizarHabitacionBD(Habitaciones h) {
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement("UPDATE HABITACIONES SET estado=? WHERE idHABITACION=?")) {
            ps.setString(1, h.getEstado());
            ps.setInt(2, h.getIdHabitacion());
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar habitación: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Busca habitacion por numero  
    public Habitaciones buscarHab(int num) {
        for (Habitaciones h : listaHabitaciones) {
            if (h.getNumero()== num) {
                return h;
            }
        }
        return null;
    }

    public List<Habitaciones> getListaHabitaciones() {
        return listaHabitaciones;
    }
}
