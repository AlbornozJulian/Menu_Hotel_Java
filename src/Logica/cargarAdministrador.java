package Logica;

import Entidades.Administrador;
import baseDatos.Conexion;
import Seguridad.EncriptarSHA256;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class cargarAdministrador {
    private final List<Administrador> listaAdmin = new ArrayList<>();
    private int contadorId = 1; // se actualiza con el último ID de la BD
    
    public cargarAdministrador(){
        inicializarContadorAdmin();
    }
    
    // Obtiene el último ID de la base para mantener el contador coherente
    private void inicializarContadorAdmin() {
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT MAX(idAdmin) FROM ADMINISTRADOR")) {
            if (rs.next()) {
                contadorId = rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"No se pudo obtener el último ID de la base: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Control del DNI admin activos  
    public boolean puedeRegistrarAdmin(String dni) {
        // Verificar si ya existe como cliente activo
        for (Administrador Ad : listaAdmin) {
            if (Ad.getDni().equals(dni) && Ad.isActivo()) {
                return false;
            }
        }
        return true;
    }
    
    // Registrar un nuevo admin
    public void agregarAdmin(String nombre, String apellido, String dni, String correo, String telefono, String contrasena) {
        if (!puedeRegistrarAdmin(dni)) {
            throw new IllegalArgumentException("El DNI ingresado ya está registrado como usuario activo.");
        }
        Administrador Ad = new Administrador(contadorId, nombre, apellido, dni, correo, telefono, contrasena);
        listaAdmin.add(Ad);
        contadorId++;
        insertarEnBD(Ad);
    }
    
    // Carga todos los Admin desde la base de datos 
    public void cargarDesdeBD() {
        listaAdmin.clear();
        String sql = "SELECT * FROM ADMINISTRADOR";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Administrador Ad = new Administrador(
                        rs.getInt("idAdmin"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("dni"),
                        rs.getString("correo"),
                        rs.getString("telefono"),
                        rs.getString("contrasena")
                );
                Ad.setActivo(rs.getString("estado").equalsIgnoreCase("activo"));
                listaAdmin.add(Ad);
            }
            if (!listaAdmin.isEmpty()) {
                contadorId = listaAdmin.get(listaAdmin.size() - 1).getIdAdmin()+ 1;
            }
            System.out.println("Administradores cargados: " + listaAdmin.size());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,"Error al cargar desde BD: " + e.getMessage(),"Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public Administrador verificarLogin(String correo, String contrasena) {
        String sql = "SELECT * FROM ADMINISTRADOR WHERE correo = ? AND contrasena = ? AND estado = 'activo'";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setString(2, EncriptarSHA256.encriptar(contrasena)); // encriptamos antes de comparar
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Administrador admin = new Administrador();
                admin.setIdAdmin(rs.getInt("idAdmin"));
                admin.setNombre(rs.getString("nombre"));
                admin.setCorreo(rs.getString("correo"));
                return admin;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void registrarInicioSesion(int idAdmin) {
        String sql = "INSERT INTO INICIOS_SESION (fechaIngreso, horaIngreso, Admin_id) VALUES (CURDATE(), CURTIME(), ?)";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAdmin);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public boolean insertarEnBD(Administrador Ad) {
        String sql = "INSERT INTO ADMINISTRADOR (nombre, apellido, dni, correo, telefono, contrasena, estado) VALUES (?, ?, ?, ?, ?, ?, 'activo')";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            // Encriptamos la contraseña antes de guardarla
            String contrasenaEncriptada = EncriptarSHA256.encriptar(Ad.getContrasena());
            ps.setString(1, Ad.getNombre());
            ps.setString(2, Ad.getApellido());
            ps.setString(3, Ad.getDni());
            ps.setString(4, Ad.getCorreo());
            ps.setString(5, Ad.getTelefono());
            ps.setString(6, contrasenaEncriptada);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public void actualizarAdminBD(Administrador Ad) {
        String sql = "UPDATE ADMINISTRADOR SET correo=?, telefono=?, contrasena=? WHERE idAdmin=?";
        try (Connection conn = Conexion.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Ad.getCorreo());
            ps.setString(2, Ad.getTelefono());
            ps.setString(3, Ad.getContrasena());
            ps.setInt(4, Ad.getIdAdmin());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error al actualizar Administrador: " + e.getMessage(),"Error BD",JOptionPane.ERROR_MESSAGE);
        }
    }

    // Busca cliente por DNI
    public Administrador buscarDniAdmin(String dni) {
        for (Administrador Ad : listaAdmin) {
            if (Ad.getDni().equalsIgnoreCase(dni)) {
                return Ad;
            }
        }
        return null;
    }
    
    // Busca cliente por ID    
    public Administrador buscarAdminPorId(int idAdmin) {
        for (Administrador Ad : listaAdmin) {
            if (Ad.getIdAdmin()== idAdmin) {
                return Ad;
            }
        }
        return null;
    }
}
