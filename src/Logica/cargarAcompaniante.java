package Logica;

import Entidades.Acompaniante;
import Entidades.Cliente;
import baseDatos.Conexion;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class cargarAcompaniante {
    private final List<Acompaniante> listaAcompaniante = new ArrayList<>();
    private int contadorId = 1; // se actualiza con el último ID de la BD
    private cargarCliente gestorCliente;

    public cargarAcompaniante(cargarCliente gestorCliente) {
        this.gestorCliente = gestorCliente;
        inicializarContadorAcompaniante();
    }
    
    public void setGestorCliente(cargarCliente gestorCliente) {
        this.gestorCliente = gestorCliente;
    }

    public cargarCliente getGestorCliente() {
        return gestorCliente;
    }

    private void inicializarContadorAcompaniante() {
        try (Connection conn = Conexion.conectar();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT MAX(idACOMPANIANTE) FROM ACOMPANIANTES")) {
            if (rs.next()) {
                contadorId = rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"No se pudo obtener el último ID de la base: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }

    // === Control cruzado de DNI entre acompañantes y clientes activos ===
    public boolean puedeRegistrarAcompaniante(String dni) {
        // Verificar si ya existe como acompañante activo
        for (Acompaniante a : listaAcompaniante) {
            if (a.getDni().equals(dni)) {
                Cliente clienteAsociado = gestorCliente.buscarClientePorId(a.getidCliente());
                if (clienteAsociado != null && clienteAsociado.isActivo()) {
                    return false;
                }
            }
        }
        // Verificar si ya está registrado como cliente activo
        if (gestorCliente != null) {
            for (Cliente c : gestorCliente.getListaClientes()) {
                if (c.getDNI().equals(dni) && c.isActivo()) {
                    return false;
                }
            }
        }
        return true;
    }

    // Registrar un nuevo acompañante
    public void agregarAcompaniante(String nombre, String apellido, String dni, int idCliente) {
        if (!puedeRegistrarAcompaniante(dni)) {
            throw new IllegalArgumentException("El DNI ingresado ya está registrado como cliente o acompañante activo.");
        }
        Acompaniante a = new Acompaniante(contadorId, nombre, apellido, dni, idCliente);
        listaAcompaniante.add(a);
        contadorId++;
        insertarEnBD(a);
    }
    
    // Inserta acompañante en la base
    private void insertarEnBD(Acompaniante a) {
        String sql = "INSERT INTO ACOMPANIANTES (nombre, apellido, dni, CLIENTE_id, estado) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getApellido());
            ps.setString(3, a.getDni());
            ps.setInt(4, a.getidCliente());
            ps.setString(5, a.isActivo() ? "activo" : "inactivo");
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"Error al insertar acompañante: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Cargar todos los acompañantes desde la base
    public void cargarDesdeBD() {
        listaAcompaniante.clear();
        String sql = "SELECT * FROM ACOMPANIANTES";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Acompaniante a = new Acompaniante(
                        rs.getInt("idACOMPANIANTE"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("dni"),
                        rs.getInt("CLIENTE_id")
                );
                a.setActivo(rs.getString("estado").equalsIgnoreCase("activo"));
                listaAcompaniante.add(a);
            }
            if (!listaAcompaniante.isEmpty()) {
                contadorId = listaAcompaniante.get(listaAcompaniante.size() - 1).getIdAcompaniante() + 1;
            }
            System.out.println("Acompañantes cargados: " + listaAcompaniante.size());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"Error al cargar acompañantes: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Actualiza un acompañante en la BD
    public void actualizarAcompanianteBD(Acompaniante a) {
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE ACOMPANIANTES SET nombre=?, apellido=? WHERE idACOMPANIANTE=?")) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getApellido());
            ps.setInt(3, a.getIdAcompaniante());
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar acompañante: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Buscar por DNI
    public Acompaniante buscarDniAcom(String dni) {
        for (Acompaniante a : listaAcompaniante) {
            if (a.getDni().equalsIgnoreCase(dni)) {
                return a;
            }
        }
        return null;
    }
    
     public List<Acompaniante> getListaAcompaniante() {
        return listaAcompaniante;
    }
}