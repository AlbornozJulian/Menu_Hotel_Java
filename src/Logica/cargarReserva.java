package Logica;

import Entidades.Reserva;
import baseDatos.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class cargarReserva {
    private final List<Reserva> listaReservas = new ArrayList<>();
    private int contadorId = 1;
    
    // Cargar todas las reservas desde la BD
    public void cargarDesdeBD() {
        listaReservas.clear();
        String sql = "SELECT * FROM RESERVAS";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Reserva r = new Reserva(
                    rs.getInt("idReserva"),
                    rs.getInt("CLIENTE_id"),
                    rs.getInt("HABITACION_id"),
                    rs.getDate("fechaIngreso"),
                    rs.getDate("fechaEgreso"),
                    rs.getString("estado"),
                    rs.getString("pago"),
                    rs.getDouble("sena")
                );
                listaReservas.add(r);
            }
            System.out.println("Reservas cargadas: " + listaReservas.size());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar reservas: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void agregarReserva(int clienteId, int habitacionId, Date fechaIngreso, Date fechaEgreso, String estado, String pago, double monto) {
        // Crear el objeto reserva
        Reserva r = new Reserva(contadorId, clienteId, habitacionId, fechaIngreso, fechaEgreso, estado, pago, monto);
        listaReservas.add(r);
        insertarReserva(r);
        contadorId++;
        JOptionPane.showMessageDialog(null, "Reserva agregada correctamente.");
    }
    
    // Insertar nueva reserva (controlando fechas y estado)
    public void insertarReserva(Reserva r) {
        String sql = "INSERT INTO RESERVAS (CLIENTE_id, HABITACION_id, fechaIngreso, fechaEgreso, estado, pago, sena) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getClienteId());
            ps.setInt(2, r.getHabitacionId());
            ps.setDate(3, new java.sql.Date(r.getFechaIngreso().getTime()));
            ps.setDate(4, new java.sql.Date(r.getFechaEgreso().getTime()));
            ps.setString(5, r.getEstado());
            ps.setString(6, r.getPago());
            ps.setDouble(7, r.getMonto());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Reserva registrada correctamente.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al insertar reserva: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void actualizarReservaBD(Reserva r) {
        String sql = "UPDATE RESERVAS SET estado=?, pago=?, sena=? WHERE idReserva=?";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getEstado());
            ps.setString(2, r.getPago());
            ps.setDouble(3, r.getMonto());
            ps.setInt(4, r.getIdReserva());
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al actualizar reserva: " + e.getMessage(),
                "Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
        
    public List<Reserva> getListaReservas() {
        return listaReservas;
    }
}
