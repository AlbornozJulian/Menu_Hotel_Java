package Logica;

import Entidades.Acompaniante;
import Entidades.Cliente;
import baseDatos.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class cargarCliente {
    private final List<Cliente> listaClientes = new ArrayList<>();
    private int contadorId = 1; // se actualiza con el último ID de la BD
    private final cargarAcompaniante gestorAcompaniante;
    
    public cargarCliente(cargarAcompaniante gestorAcompaniante) {
        this.gestorAcompaniante = gestorAcompaniante;
        inicializarContadorClientes();
    }
    
// Obtiene el último ID de la base para mantener el contador coherente
    private void inicializarContadorClientes() {
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT MAX(idCLIENTE) FROM CLIENTES")) {
            if (rs.next()) {
                contadorId = rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"No se pudo obtener el último ID de la base: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Control cruzado de DNI entre clientes y acompañantes activos  
    public boolean puedeRegistrarCliente(String dni) {
        // Verificar si ya existe como cliente activo
        for (Cliente c : listaClientes) {
            if (c.getDNI().equals(dni) && c.isActivo()) {
                return false;
            }
        }
        // Verificar si está como acompañante de un cliente activo
        if (gestorAcompaniante != null) {
            for (Acompaniante a : gestorAcompaniante.getListaAcompaniante()) {
                // Buscar el cliente asociado según el idCliente
                Cliente clienteAsociado = buscarClientePorId(a.getidCliente());
                if (a.getDni().equals(dni) && clienteAsociado != null && clienteAsociado.isActivo()) {
                    return false;
                }
            }
        }
        return true;
    }
    
    // Registrar un nuevo cliente en memoria y en base de datos
    public void agregarCliente(String nombre, String apellido, String dni, String correo, String tel) {
        if (!puedeRegistrarCliente(dni)) {
            throw new IllegalArgumentException("El DNI ingresado ya está registrado o pertenece a un acompañante activo.");
        }
        LocalDate fechaActual = LocalDate.now();
        Date fechaSQL = Date.valueOf(fechaActual); // conversión de LocalDate a java.sql.Date
        Cliente c = new Cliente(contadorId, nombre, apellido, dni, correo, tel, fechaSQL);
        c.setActivo(true);
        listaClientes.add(c);
        contadorId++;
        insertarClienteBD(c);
    }
    
    // Inserta el cliente en la base de datos con fecha y hora de registro
    private void insertarClienteBD(Cliente c) {
        String sql = "INSERT INTO CLIENTES (nombre, apellido, dni, correo, telefono, estado, fechaRegistro) VALUES (?, ?, ?, ?, ?, ?, CURDATE())";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setString(3, c.getDNI());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getTelefono());
            ps.setString(6, c.isActivo() ? "activo" : "inactivo");
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"Error al insertar cliente en la base: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Carga todos los clientes desde la base de datos 
    public void cargarDesdeBD() {
        listaClientes.clear();
        String sql = "SELECT * FROM CLIENTES";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getInt("idCLIENTE"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("dni"),
                        rs.getString("correo"),
                        rs.getString("telefono"),
                        rs.getDate("fechaRegistro")
                );
                c.setActivo(rs.getString("estado").equalsIgnoreCase("activo"));
                listaClientes.add(c);
            }
            if (!listaClientes.isEmpty()) {
                contadorId = listaClientes.get(listaClientes.size() - 1).getIdCliente() + 1;
            }
            System.out.println("Clientes cargados: " + listaClientes.size());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"Error al cargar desde BD: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Actualiza un cliente específico 
    public void actualizarClienteBD(Cliente c) {
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement("UPDATE CLIENTES SET nombre=?, apellido=?, correo=?, telefono=? WHERE idCLIENTE=?")) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefono());
            ps.setInt(5, c.getIdCliente());
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar cliente: " + e.getMessage(),"Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Busca cliente por DNI
    public Cliente buscarDniCliente(String dni) {
        for (Cliente c : listaClientes) {
            if (c.getDNI().equalsIgnoreCase(dni)) {
                return c;
            }
        }
        return null;
    }
    
    // Busca cliente por ID    
    public Cliente buscarClientePorId(int idCliente) {
        for (Cliente c : listaClientes) {
            if (c.getIdCliente() == idCliente) {
                return c;
            }
        }
        return null;
    }
    
    public List<Cliente> getListaClientes() {
        return listaClientes;
    }
} 