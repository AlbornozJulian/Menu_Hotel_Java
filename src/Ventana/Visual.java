package Ventana;

import Entidades.Cliente;
import Entidades.Acompaniante;
import Entidades.Habitaciones;
import Entidades.Reserva;
import Entidades.TipoHabitacion;
import Entidades.Administrador;

import Logica.cargarCliente;
import Logica.cargarAcompaniante;
import Logica.cargarTipoHabitacion;
import Logica.cargarHabitacion;
import Logica.cargarReserva;
import Logica.cargarAdministrador;
import Seguridad.EncriptarSHA256;

import baseDatos.Conexion;

import java.text.SimpleDateFormat;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class Visual extends javax.swing.JPanel {
    private DefaultTableModel mt;
    private DefaultTableModel mt2;
    private DefaultTableModel mt3;
    private DefaultTableModel mt4;
    private boolean modoEdicion = false;
    private String tablaEnEdicion = "";  // puede valer "CLIENTES", "HABITACIONES", "RESERVAS", etc.
    
    private cargarCliente gC1;
    private cargarAcompaniante gA1;   
    private cargarTipoHabitacion gT1;
    private cargarHabitacion gH1;
    private cargarReserva gR1;
    private cargarAdministrador gAd;
    
    public boolean band = false;
    private String DNIC = "";
    private int idC = 0;
    private int idT = 0;
    private int idH = 0;
    
    public Visual() {
        initComponents();
        // Crear instancias sin conexión inicial
        gA1 = new cargarAcompaniante(null);
        gC1 = new cargarCliente(gA1);
        gT1 = new cargarTipoHabitacion();
        gH1 = new cargarHabitacion();
        gR1 = new cargarReserva();
        gAd = new cargarAdministrador();
        // Ahora que gC1 ya existe, le pasamos la referencia al gestor de acompañantes
        gA1.setGestorCliente(gC1);
        // Crea el modelo y lo asocia a la tabla
        inicializarModelos();
        // Cargar datos desde la base de datos
        gC1.cargarDesdeBD();
        actualizarTablaClientes();
        gA1.cargarDesdeBD();
        actualizarTablaAcompaniante();
        gT1.cargarDesdeBD();
        gH1.cargarDesdeBD();
        cargaTablaTipoMasHab();
        gR1.cargarDesdeBD();
        cargaTablaReservas();
        gAd.cargarDesdeBD();
    }
    
    private void inicializarModelos() {
        mt = new DefaultTableModel(new Object[]{"N° CLIENTE", "NOMBRE", "APELLIDO", "DNI", "CORREO", "TELEFONO", "FECHA REGISTRO"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return modoEdicion && tablaEnEdicion.equals("CLIENTES") && (column == 1 || column == 2 || column == 4 || column == 5);
            }
        };
        mt2 = new DefaultTableModel(new Object[]{"N° ACOMPAÑANTE", "NOMBRE", "APELLIDO", "DNI", "N° CLIENTE ASOCIADO"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return modoEdicion && tablaEnEdicion.equals("CLIENTES") && (column == 1 || column == 2);
            }
        };
        mt3 = new DefaultTableModel(new Object[]{"N° HABITACION", "TIPO", "DESCRIPCION", "PRECIO", "ESTADO"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return modoEdicion && tablaEnEdicion.equals("HABITACIONES") && (column == 1 || column == 2 || column == 3 || column == 4);
            }
        };
        mt4 = new DefaultTableModel(new Object[]{"NOMBRE","APELLIDO","DNI","N° HABITACION","FECHA INGRESO","FECHA EGRESO","ESTADO RESERVA","ESTADO PAGO","SEÑA"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return modoEdicion && tablaEnEdicion.equals("RESERVAS") && (column == 6 || column == 7 || column == 8);
            }
        };
        tablaClientes.setModel(mt);
        tablaAcompaniante.setModel(mt2);
        tablaTiposHab.setModel(mt3);
        tablaReserva.setModel(mt4);
    }
    
    private void habilitarEdicion(String tipoTabla, boolean activar) {
        modoEdicion = activar;
        tablaEnEdicion = activar ? tipoTabla : ""; // activa la tabla o limpia si se desactiva
        String mensaje;
        switch (tipoTabla) {
            case "CLIENTES" :{
                mensaje = "Modo edición activado para CLIENTES y ACOMPAÑANTES";
                break;
            }
            case "HABITACIONES" : {
                mensaje = "Modo edición activado para HABITACIONES";
                break;
            }
            case "RESERVAS" : {
                mensaje = "Modo edición activado para RESERVAS";
                break;
            }
            default : {
                mensaje = "Modo edición desactivado";
                break;
            }
        }

        JOptionPane.showMessageDialog(this, activar ? mensaje : "Modo edición desactivado.");
    }
    
    private void actualizarCambiosCA(){
        // === Actualizar Clientes ===
        for (int i = 0; i < mt.getRowCount(); i++) {
            int id = Integer.parseInt(mt.getValueAt(i, 0).toString());
            String nombre = mt.getValueAt(i, 1).toString();
            String apellido = mt.getValueAt(i, 2).toString();
            String correo = mt.getValueAt(i, 4).toString();
            String telefono = mt.getValueAt(i, 5).toString();
            for (Cliente c : gC1.getListaClientes()) {
                if (c.getIdCliente() == id) {
                    c.setNombre(nombre);
                    c.setApellido(apellido);
                    c.setEmail(correo);
                    c.setTelefono(telefono);
                    gC1.actualizarClienteBD(c);
                    break;
                }
            }
        }
        // === Actualizar Acompañantes ===
        for (int i = 0; i < mt2.getRowCount(); i++) {
            int id = Integer.parseInt(mt2.getValueAt(i, 0).toString());
            String nombre = mt2.getValueAt(i, 1).toString();
            String apellido = mt2.getValueAt(i, 2).toString();
            for (Acompaniante a : gA1.getListaAcompaniante()) {
                if (a.getIdAcompaniante() == id) {
                    a.setNombre(nombre);
                    a.setApellido(apellido);
                    gA1.actualizarAcompanianteBD(a);
                    break;
                }
            }
        }
        habilitarEdicion("", false);
        JOptionPane.showMessageDialog(this, "Datos actualizados correctamente.");
    }
    
    private void actualizarCambiosTH() {
        for (int i = 0; i < mt3.getRowCount(); i++) {
            int numero = Integer.parseInt(mt3.getValueAt(i, 0).toString());
            String nombreTipo = mt3.getValueAt(i, 1).toString();
            String descripcion = mt3.getValueAt(i, 2).toString();
            double precio = Double.parseDouble(mt3.getValueAt(i, 3).toString());
            String estado = mt3.getValueAt(i, 4).toString();
            // === Buscar la habitación por número ===
            for (Habitaciones h : gH1.getListaHabitaciones()) {
                if (h.getNumero() == numero) {
                    // === Actualizar estado ===
                    h.setEstado(estado);
                    gH1.actualizarHabitacionBD(h);
                    // === Buscar tipo asociado ===
                    for (TipoHabitacion t : gT1.getListaTipos()) {
                        if (t.getIdTipo() == h.getTipoId()) {
                            // Actualizar tipo (columnas 1,2,3)
                            t.setNombre(nombreTipo);
                            t.setDescripcion(descripcion);
                            t.setPrecio(precio);
                            gT1.actualizarTipoHabitacionBD(t);
                            break;
                        }
                    }
                    break;
                }
            }
        }
        habilitarEdicion("", false);
        JOptionPane.showMessageDialog(this, "Datos actualizados correctamente.");
    }
    
    private void actualizarCambiosReserva() {
        // === Actualizar Reservas ===
        for (int i = 0; i < mt4.getRowCount(); i++) {
            // Datos editables
            String estado = mt4.getValueAt(i, 6).toString();
            String pago = mt4.getValueAt(i, 7).toString();
            double sena = Double.parseDouble(mt4.getValueAt(i, 8).toString());

            // Datos para identificar la reserva
            String dni = mt4.getValueAt(i, 2).toString();
            int numHabitacion = Integer.parseInt(mt4.getValueAt(i, 3).toString());

            // Buscar cliente y habitación usando tus funciones
            Cliente cliente = gC1.buscarDniCliente(dni);
            Habitaciones habitacion = gH1.buscarHab(numHabitacion);

            if (cliente != null && habitacion != null) {
                // Buscar reserva en memoria que coincida con esos IDs
                for (Reserva r : gR1.getListaReservas()) {
                    if (r.getClienteId() == cliente.getIdCliente() &&
                        r.getHabitacionId() == habitacion.getIdHabitacion()) {

                        // Actualizar valores en memoria
                        r.setEstado(estado);
                        r.setPago(pago);
                        r.setMonto(sena);

                        // Actualizar en base de datos
                        gR1.actualizarReservaBD(r);
                        break;
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "No se encontró cliente o habitación para la reserva (DNI: " + dni + ", Habitación: " + numHabitacion + ")","Error de datos", JOptionPane.WARNING_MESSAGE);
            }
        }
        habilitarEdicion("", false);
        JOptionPane.showMessageDialog(this, "Reservas actualizadas correctamente.");
    }
    
    private void actualizarTablaClientes() {
        mt.setRowCount(0); // Limpia la tabla antes de cargar
        gC1.getListaClientes().forEach((c) -> {
            mt.addRow(new Object[]{
                c.getIdCliente(),
                c.getNombre(),
                c.getApellido(),
                c.getDNI(),
                c.getEmail(),
                c.getTelefono(),
                c.getFechaRegistro()
            });
        });
    }
    
    private void actualizarTablaAcompaniante() {
        mt2.setRowCount(0); // Limpia la tabla antes de cargar
        gA1.getListaAcompaniante().forEach((a) -> {
            mt2.addRow(new Object[]{
                a.getIdAcompaniante(),
                a.getNombre(),
                a.getApellido(),
                a.getDni(),
                a.getidCliente()
            });
        });
    }

    private void cargaTablaTipoMasHab() {
        mt3.setRowCount(0); // Limpia la tabla antes de cargar
        String sql = "SELECT T.nombre AS TIPO, T.descripcion AS DESCRIPCION, " +
                     "T.precio AS PRECIO, H.numero AS NUMERO, H.estado AS ESTADO " +
                     "FROM HABITACIONES H " +
                     "INNER JOIN TIPOS_HABITACIONES T ON H.TIPO_id = T.idTIPO";
        try (Connection conn = Conexion.conectar();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mt3.addRow(new Object[]{
                    rs.getInt("NUMERO"),
                    rs.getString("TIPO"),
                    rs.getString("DESCRIPCION"),
                    rs.getBigDecimal("PRECIO"),
                    rs.getString("ESTADO")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos desde la base: " + e.getMessage(),"Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cargaTablaReservas() {
        mt4.setRowCount(0); // Limpia la tabla antes de cargar
        String sql = "SELECT c.nombre, c.apellido, c.dni, " +
                     "h.numero, r.fechaIngreso, r.fechaEgreso, " +
                     "r.estado, r.pago, r.sena " +
                     "FROM clientes c " +
                     "INNER JOIN reservas r ON c.idCLIENTE = r.CLIENTE_id " +
                     "INNER JOIN habitaciones h ON r.HABITACION_id = h.idHABITACION";
        try (Connection conn = Conexion.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mt4.addRow(new Object[]{
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("dni"),
                    rs.getInt("numero"),
                    rs.getDate("fechaIngreso"),
                    rs.getDate("fechaEgreso"),
                    rs.getString("estado"),
                    rs.getString("pago"),
                    rs.getDouble("sena")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos desde la base: " + e.getMessage(),"Error SQL",JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        menuHotel = new javax.swing.JPanel();
        botonPantallaTablasClientes = new javax.swing.JButton();
        botonPantallaTablasRes = new javax.swing.JButton();
        botonPantallaTablasUsuario = new javax.swing.JButton();
        botonPantallaTablasHab = new javax.swing.JButton();
        botonSalir = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        Titulo = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        Menu = new javax.swing.JTabbedPane();
        Ventana0 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaClientes = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        ventanaAgregarCliente = new javax.swing.JButton();
        ventanaBuscarCliente = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablaAcompaniante = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        botonEditarTablasC = new javax.swing.JButton();
        botonActualizarTablasC = new javax.swing.JButton();
        Ventana1 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        nomCliente1 = new javax.swing.JTextField();
        apCliente1 = new javax.swing.JTextField();
        dniCliente1 = new javax.swing.JTextField();
        correoCliente1 = new javax.swing.JTextField();
        telefonoCliente1 = new javax.swing.JTextField();
        botonIngresarCliente = new javax.swing.JButton();
        jLabel21 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        dniAcom1 = new javax.swing.JTextField();
        apAcom1 = new javax.swing.JTextField();
        nomAcom1 = new javax.swing.JTextField();
        botonIngresarAcom = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        tituloCliente = new javax.swing.JLabel();
        tituloAcom = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        Ventana2 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        botonBuscarAcom = new javax.swing.JButton();
        dniCliente2 = new javax.swing.JTextField();
        nomCliente2 = new javax.swing.JTextField();
        apCliente2 = new javax.swing.JTextField();
        correoCliente2 = new javax.swing.JTextField();
        telefonoCliente2 = new javax.swing.JTextField();
        estadoCliente2 = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        estadoAcom3 = new javax.swing.JTextField();
        nomAcom2 = new javax.swing.JTextField();
        dniAcom2 = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        labelBuscar = new javax.swing.JLabel();
        labelBuscar1 = new javax.swing.JLabel();
        botonRestablecerBusqueda = new javax.swing.JButton();
        jLabel28 = new javax.swing.JLabel();
        apAcom3 = new javax.swing.JTextField();
        numCliente3 = new javax.swing.JTextField();
        jLabel29 = new javax.swing.JLabel();
        botonBuscarCliente = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        seleccionTipo = new javax.swing.JComboBox<>();
        jScrollPane4 = new javax.swing.JScrollPane();
        textoTipos = new javax.swing.JTextArea();
        precioTipos = new javax.swing.JTextField();
        cargarTipo = new javax.swing.JButton();
        cargarHabitacion = new javax.swing.JButton();
        jLabel45 = new javax.swing.JLabel();
        numHabitacion = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        seleccionEstados = new javax.swing.JComboBox<>();
        jPanel8 = new javax.swing.JPanel();
        tituloHabitaciones = new javax.swing.JLabel();
        tituloTipos = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        tablaTiposHab = new javax.swing.JTable();
        jPanel12 = new javax.swing.JPanel();
        botonEditarTablasH = new javax.swing.JButton();
        botonActualizarTablasH = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        tituloTipos1 = new javax.swing.JLabel();
        dniCliente3 = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        numHabitacion1 = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        seleccionPago = new javax.swing.JComboBox<>();
        botonCargaReserva = new javax.swing.JButton();
        dateFechaSalida = new com.toedter.calendar.JDateChooser();
        dateFechaIgreso = new com.toedter.calendar.JDateChooser();
        jScrollPane6 = new javax.swing.JScrollPane();
        tablaReserva = new javax.swing.JTable();
        jLabel47 = new javax.swing.JLabel();
        montoSena = new javax.swing.JTextField();
        jPanel14 = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        botonEditarTablasR = new javax.swing.JButton();
        botonActualizarTablasR = new javax.swing.JButton();
        jPanel13 = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        tituloCliente1 = new javax.swing.JLabel();
        dniAdmin = new javax.swing.JTextField();
        nomAdmin = new javax.swing.JTextField();
        apeAdmin = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        botonEditarTelAdmin = new javax.swing.JButton();
        botonEditarContraAdmin = new javax.swing.JButton();
        botonBuscarAdmin = new javax.swing.JButton();
        telAdmin = new javax.swing.JTextField();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        correoAdmin = new javax.swing.JTextField();
        botonEditarCorreoAdmin = new javax.swing.JButton();

        setMinimumSize(new java.awt.Dimension(1200, 700));
        setPreferredSize(new java.awt.Dimension(1300, 700));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        menuHotel.setBackground(new java.awt.Color(20, 114, 255));
        menuHotel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        botonPantallaTablasClientes.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonPantallaTablasClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Cliente.32.png"))); // NOI18N
        botonPantallaTablasClientes.setText("CLIENTES   ");
        botonPantallaTablasClientes.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonPantallaTablasClientes.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonPantallaTablasClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonPantallaTablasClientesActionPerformed(evt);
            }
        });
        menuHotel.add(botonPantallaTablasClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, 180, 50));

        botonPantallaTablasRes.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonPantallaTablasRes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Reserva.32.png"))); // NOI18N
        botonPantallaTablasRes.setText("RESERVAS   ");
        botonPantallaTablasRes.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonPantallaTablasRes.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonPantallaTablasRes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonPantallaTablasResActionPerformed(evt);
            }
        });
        menuHotel.add(botonPantallaTablasRes, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 330, 180, 50));

        botonPantallaTablasUsuario.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonPantallaTablasUsuario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Usuario.32.png"))); // NOI18N
        botonPantallaTablasUsuario.setText("USUARIO   ");
        botonPantallaTablasUsuario.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonPantallaTablasUsuario.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonPantallaTablasUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonPantallaTablasUsuarioActionPerformed(evt);
            }
        });
        menuHotel.add(botonPantallaTablasUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 390, 180, 50));

        botonPantallaTablasHab.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonPantallaTablasHab.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Hab.32.png"))); // NOI18N
        botonPantallaTablasHab.setText("HABITACIONES  ");
        botonPantallaTablasHab.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonPantallaTablasHab.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonPantallaTablasHab.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonPantallaTablasHabActionPerformed(evt);
            }
        });
        menuHotel.add(botonPantallaTablasHab, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 270, 180, 50));

        botonSalir.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonSalir.setText("SALIR");
        botonSalir.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonSalir.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonSalirActionPerformed(evt);
            }
        });
        menuHotel.add(botonSalir, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 540, 120, 40));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Logo.png"))); // NOI18N
        menuHotel.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jButton4.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Informe.32.png"))); // NOI18N
        jButton4.setText("INFORMES   ");
        jButton4.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        jButton4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        menuHotel.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 450, 180, 50));

        add(menuHotel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 90, 200, 630));

        Titulo.setBackground(new java.awt.Color(51, 153, 255));
        Titulo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Elephant", 1, 36)); // NOI18N
        jLabel2.setText("HOTEL CATALINAS PARK TUCUMAN");
        Titulo.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 840, 80));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Estrellas.png"))); // NOI18N
        Titulo.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(1140, 40, -1, -1));

        add(Titulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(-8, 0, 1380, 90));

        Ventana0.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaClientes.setBackground(new java.awt.Color(204, 204, 204));
        tablaClientes.setFont(new java.awt.Font("Cambria", 1, 14)); // NOI18N
        tablaClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tablaClientes);

        Ventana0.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 1160, 220));

        jPanel1.setBackground(new java.awt.Color(20, 114, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        ventanaAgregarCliente.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        ventanaAgregarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Anotar.32.png"))); // NOI18N
        ventanaAgregarCliente.setText("REGISTRAR CLIENTES");
        ventanaAgregarCliente.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        ventanaAgregarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ventanaAgregarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ventanaAgregarClienteActionPerformed(evt);
            }
        });
        jPanel1.add(ventanaAgregarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 20, 240, 40));

        ventanaBuscarCliente.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        ventanaBuscarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Busqueda.32.png"))); // NOI18N
        ventanaBuscarCliente.setText("BUSCAR CLIENTES");
        ventanaBuscarCliente.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        ventanaBuscarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ventanaBuscarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ventanaBuscarClienteActionPerformed(evt);
            }
        });
        jPanel1.add(ventanaBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 20, 220, 40));

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Cambria", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Gestión de clientes");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, -1, -1));

        Ventana0.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1190, 80));

        tablaAcompaniante.setBackground(new java.awt.Color(204, 204, 204));
        tablaAcompaniante.setFont(new java.awt.Font("Cambria", 1, 14)); // NOI18N
        tablaAcompaniante.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(tablaAcompaniante);

        Ventana0.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 380, 1160, 220));

        jPanel2.setBackground(new java.awt.Color(20, 114, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        Ventana0.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 600, 1190, 30));

        jPanel5.setBackground(new java.awt.Color(20, 114, 255));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setBackground(new java.awt.Color(255, 255, 255));
        jLabel6.setFont(new java.awt.Font("Cambria", 1, 36)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Gestión de acompañantes");
        jPanel5.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, -1, -1));

        botonEditarTablasC.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonEditarTablasC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Editar.32.png"))); // NOI18N
        botonEditarTablasC.setText("EDITAR TABLAS");
        botonEditarTablasC.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonEditarTablasC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonEditarTablasC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonEditarTablasCActionPerformed(evt);
            }
        });
        jPanel5.add(botonEditarTablasC, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 20, 200, 40));

        botonActualizarTablasC.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonActualizarTablasC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Carga.32.png"))); // NOI18N
        botonActualizarTablasC.setText("ACTUALIZAR TABLAS");
        botonActualizarTablasC.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonActualizarTablasC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonActualizarTablasC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonActualizarTablasCActionPerformed(evt);
            }
        });
        jPanel5.add(botonActualizarTablasC, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 20, 240, 40));

        Ventana0.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 300, 1190, 80));

        Menu.addTab("0", Ventana0);

        Ventana1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel13.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel13.setText("NOMBRE");
        Ventana1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 230, -1, 20));

        jLabel14.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel14.setText("APELLIDO");
        Ventana1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 280, -1, 20));

        jLabel15.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel15.setText("DNI");
        Ventana1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 330, -1, 20));

        jLabel16.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel16.setText("CORREO");
        Ventana1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 380, -1, 20));

        jLabel10.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel10.setText("TELEFONO");
        Ventana1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 430, -1, 20));

        nomCliente1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(nomCliente1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 220, 180, 30));

        apCliente1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(apCliente1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 270, 180, 30));

        dniCliente1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(dniCliente1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 320, 180, 30));

        correoCliente1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(correoCliente1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 370, 180, 30));

        telefonoCliente1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(telefonoCliente1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 420, 180, 30));

        botonIngresarCliente.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonIngresarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Ok.32.png"))); // NOI18N
        botonIngresarCliente.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonIngresarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonIngresarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonIngresarClienteActionPerformed(evt);
            }
        });
        Ventana1.add(botonIngresarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 420, 50, 40));

        jLabel21.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel21.setText("NOMBRE");
        Ventana1.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 220, -1, 20));

        jLabel17.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel17.setText("APELLIDO");
        Ventana1.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 270, -1, 20));

        jLabel18.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel18.setText("DNI");
        Ventana1.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 320, -1, 20));

        dniAcom1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(dniAcom1, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 310, 180, 30));

        apAcom1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(apAcom1, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 260, 180, 30));

        nomAcom1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana1.add(nomAcom1, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 210, 180, 30));

        botonIngresarAcom.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonIngresarAcom.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Ok.32.png"))); // NOI18N
        botonIngresarAcom.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonIngresarAcom.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonIngresarAcom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonIngresarAcomActionPerformed(evt);
            }
        });
        Ventana1.add(botonIngresarAcom, new org.netbeans.lib.awtextra.AbsoluteConstraints(1050, 310, 50, 40));

        jPanel4.setBackground(new java.awt.Color(20, 114, 255));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tituloCliente.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        tituloCliente.setForeground(new java.awt.Color(255, 255, 255));
        tituloCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Registro.32.png"))); // NOI18N
        tituloCliente.setText("INGRESE LOS DATOS DEL CLIENTE");
        jPanel4.add(tituloCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 50, 430, -1));

        tituloAcom.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        tituloAcom.setForeground(new java.awt.Color(255, 255, 255));
        tituloAcom.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Registro.32.png"))); // NOI18N
        tituloAcom.setText("INGRESE LOS DATOS DEL ACOMPAÑANTE");
        jPanel4.add(tituloAcom, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 50, 500, -1));

        Ventana1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1200, 140));

        jPanel10.setBackground(new java.awt.Color(20, 114, 255));
        jPanel10.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        Ventana1.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 600, 1190, 30));

        Menu.addTab("1", Ventana1);

        Ventana2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel12.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel12.setText("ESTADO");
        Ventana2.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 450, -1, 20));

        jLabel22.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel22.setText("NOMBRE");
        Ventana2.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 250, -1, 20));

        jLabel11.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel11.setText("TELEFONO");
        Ventana2.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 400, -1, 20));

        jLabel23.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel23.setText("CORREO");
        Ventana2.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 350, -1, 20));

        jLabel24.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel24.setText("DNI CLIENTE");
        Ventana2.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 200, -1, 20));

        jLabel25.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel25.setText("APELLIDO");
        Ventana2.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 300, -1, 20));

        botonBuscarAcom.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonBuscarAcom.setText("BUSCAR");
        botonBuscarAcom.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonBuscarAcom.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonBuscarAcom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonBuscarAcomActionPerformed(evt);
            }
        });
        Ventana2.add(botonBuscarAcom, new org.netbeans.lib.awtextra.AbsoluteConstraints(970, 510, 150, 40));

        dniCliente2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(dniCliente2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 190, 180, 30));

        nomCliente2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(nomCliente2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 240, 180, 30));

        apCliente2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(apCliente2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 290, 180, 30));

        correoCliente2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(correoCliente2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 340, 180, 30));

        telefonoCliente2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(telefonoCliente2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 390, 180, 30));

        estadoCliente2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(estadoCliente2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 440, 180, 30));

        jLabel27.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel27.setText("DNI ACOMPAÑANTE ");
        jLabel27.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        Ventana2.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 200, -1, 20));

        jLabel30.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel30.setText("NOMBRE");
        jLabel30.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        Ventana2.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 250, -1, 20));

        jLabel26.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel26.setText("ESTADO");
        jLabel26.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        Ventana2.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 400, -1, 20));

        estadoAcom3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(estadoAcom3, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 390, 180, 30));

        nomAcom2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(nomAcom2, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 240, 180, 30));

        dniAcom2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(dniAcom2, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 190, 180, 30));

        jPanel3.setBackground(new java.awt.Color(20, 114, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        labelBuscar.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        labelBuscar.setForeground(new java.awt.Color(255, 255, 255));
        labelBuscar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Lupa.32.png"))); // NOI18N
        labelBuscar.setText("INGRESE EL DNI DEL CLIENTE A BUSCAR");
        jPanel3.add(labelBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 500, -1));

        labelBuscar1.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        labelBuscar1.setForeground(new java.awt.Color(255, 255, 255));
        labelBuscar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Lupa.32.png"))); // NOI18N
        labelBuscar1.setText("INGRESE EL DNI DEL ACOMPAÑANTE A BUSCAR");
        labelBuscar1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        jPanel3.add(labelBuscar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 50, 580, -1));

        botonRestablecerBusqueda.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonRestablecerBusqueda.setText("RESTABLECER");
        botonRestablecerBusqueda.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonRestablecerBusqueda.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonRestablecerBusqueda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonRestablecerBusquedaActionPerformed(evt);
            }
        });
        jPanel3.add(botonRestablecerBusqueda, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 150, 40));

        Ventana2.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1190, 140));

        jLabel28.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel28.setText("APELLIDO");
        jLabel28.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        Ventana2.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 300, -1, 20));

        apAcom3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(apAcom3, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 290, 180, 30));

        numCliente3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        Ventana2.add(numCliente3, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 340, 180, 30));

        jLabel29.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel29.setText("N° CLIENTE ASOCIADO");
        jLabel29.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        Ventana2.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 350, -1, 20));

        botonBuscarCliente.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonBuscarCliente.setText("BUSCAR");
        botonBuscarCliente.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonBuscarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonBuscarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonBuscarClienteActionPerformed(evt);
            }
        });
        Ventana2.add(botonBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 500, 150, 40));

        jPanel11.setBackground(new java.awt.Color(20, 114, 255));
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        Ventana2.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 600, 1190, 30));

        Menu.addTab("2", Ventana2);

        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel39.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel39.setText("PRECIO");
        jPanel7.add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 300, -1, 20));

        jLabel38.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel38.setText("DESCRIPCION :");
        jPanel7.add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 240, -1, 20));

        jLabel37.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel37.setText("TIPO");
        jPanel7.add(jLabel37, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 160, -1, 20));

        seleccionTipo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        seleccionTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Simple", "Doble", "Suite", "Familiar" }));
        jPanel7.add(seleccionTipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 150, 150, 30));

        textoTipos.setColumns(20);
        textoTipos.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        textoTipos.setRows(5);
        jScrollPane4.setViewportView(textoTipos);

        jPanel7.add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 200, 340, 60));

        precioTipos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel7.add(precioTipos, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 290, 90, 30));

        cargarTipo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Ok.32.png"))); // NOI18N
        cargarTipo.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        cargarTipo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cargarTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cargarTipoActionPerformed(evt);
            }
        });
        jPanel7.add(cargarTipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 290, -1, -1));

        cargarHabitacion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Ok.32.png"))); // NOI18N
        cargarHabitacion.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        cargarHabitacion.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cargarHabitacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cargarHabitacionActionPerformed(evt);
            }
        });
        jPanel7.add(cargarHabitacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(1050, 220, -1, -1));

        jLabel45.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel45.setText("N° HABITACION");
        jPanel7.add(jLabel45, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 230, -1, 20));

        numHabitacion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel7.add(numHabitacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(920, 220, 80, 30));

        jLabel19.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel19.setText("ESTADO");
        jPanel7.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 160, -1, 20));

        seleccionEstados.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        seleccionEstados.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Libre", "Mantenimiento" }));
        jPanel7.add(seleccionEstados, new org.netbeans.lib.awtextra.AbsoluteConstraints(920, 150, 150, 30));

        jPanel8.setBackground(new java.awt.Color(20, 114, 255));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tituloHabitaciones.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        tituloHabitaciones.setForeground(new java.awt.Color(255, 255, 255));
        tituloHabitaciones.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Anotar.32.png"))); // NOI18N
        tituloHabitaciones.setText("Gestión de habitaciones");
        jPanel8.add(tituloHabitaciones, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 30, 310, -1));

        tituloTipos.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        tituloTipos.setForeground(new java.awt.Color(255, 255, 255));
        tituloTipos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Anotar.32.png"))); // NOI18N
        tituloTipos.setText("Gestión de tipos");
        jPanel8.add(tituloTipos, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 30, 220, -1));

        jPanel7.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1190, 90));

        jPanel15.setBackground(new java.awt.Color(20, 114, 255));
        jPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaTiposHab.setBackground(new java.awt.Color(204, 204, 204));
        tablaTiposHab.setFont(new java.awt.Font("Cambria", 1, 14)); // NOI18N
        tablaTiposHab.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane7.setViewportView(tablaTiposHab);

        jPanel15.add(jScrollPane7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 1160, 220));

        jPanel7.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 370, 1190, 260));

        jPanel12.setBackground(new java.awt.Color(20, 114, 255));
        jPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        botonEditarTablasH.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonEditarTablasH.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Editar.32.png"))); // NOI18N
        botonEditarTablasH.setText("EDITAR TABLA");
        botonEditarTablasH.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonEditarTablasH.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonEditarTablasH.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonEditarTablasHActionPerformed(evt);
            }
        });
        jPanel12.add(botonEditarTablasH, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 240, 40));

        botonActualizarTablasH.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonActualizarTablasH.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Carga.32.png"))); // NOI18N
        botonActualizarTablasH.setText("ACTUALIZAR TABLA");
        botonActualizarTablasH.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonActualizarTablasH.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonActualizarTablasH.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonActualizarTablasHActionPerformed(evt);
            }
        });
        jPanel12.add(botonActualizarTablasH, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 20, 240, 40));

        jPanel7.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 300, 560, 70));

        Menu.addTab("3", jPanel7);

        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel9.setBackground(new java.awt.Color(20, 114, 255));
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tituloTipos1.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        tituloTipos1.setForeground(new java.awt.Color(255, 255, 255));
        tituloTipos1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Anotar.32.png"))); // NOI18N
        tituloTipos1.setText("Gestión de reserva");
        jPanel9.add(tituloTipos1, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 30, 260, -1));

        jPanel6.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1190, 90));

        dniCliente3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel6.add(dniCliente3, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 150, 180, 30));

        jLabel31.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel31.setText("DNI CLIENTE");
        jPanel6.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 160, -1, 20));

        jLabel46.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel46.setText("N° HABITACION");
        jPanel6.add(jLabel46, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 210, -1, 20));

        numHabitacion1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel6.add(numHabitacion1, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 200, 80, 30));

        jLabel20.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel20.setText("FECHA DE INGRESO");
        jPanel6.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 260, -1, 20));

        jLabel32.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel32.setText("FECHA DE SALIDA");
        jPanel6.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 310, -1, 20));

        jLabel33.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel33.setText("SEÑA RESERVA");
        jPanel6.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 150, 180, 20));

        seleccionPago.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        seleccionPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pendiente", "Pagado" }));
        jPanel6.add(seleccionPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(910, 140, 150, 30));

        botonCargaReserva.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonCargaReserva.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Ok.32.png"))); // NOI18N
        botonCargaReserva.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonCargaReserva.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonCargaReserva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonCargaReservaActionPerformed(evt);
            }
        });
        jPanel6.add(botonCargaReserva, new org.netbeans.lib.awtextra.AbsoluteConstraints(1050, 200, -1, -1));
        jPanel6.add(dateFechaSalida, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 300, 180, 30));
        jPanel6.add(dateFechaIgreso, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 250, 180, 30));

        tablaReserva.setBackground(new java.awt.Color(204, 204, 204));
        tablaReserva.setFont(new java.awt.Font("Cambria", 1, 14)); // NOI18N
        tablaReserva.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane6.setViewportView(tablaReserva);

        jPanel6.add(jScrollPane6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 380, 1160, 220));

        jLabel47.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel47.setText("MONTO");
        jPanel6.add(jLabel47, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 210, -1, 20));

        montoSena.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel6.add(montoSena, new org.netbeans.lib.awtextra.AbsoluteConstraints(910, 200, 80, 30));

        jPanel14.setBackground(new java.awt.Color(20, 114, 255));
        jPanel14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel6.add(jPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 370, 1190, 270));

        jPanel16.setBackground(new java.awt.Color(20, 114, 255));
        jPanel16.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        botonEditarTablasR.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonEditarTablasR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Editar.32.png"))); // NOI18N
        botonEditarTablasR.setText("EDITAR TABLA");
        botonEditarTablasR.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonEditarTablasR.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonEditarTablasR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonEditarTablasRActionPerformed(evt);
            }
        });
        jPanel16.add(botonEditarTablasR, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 240, 40));

        botonActualizarTablasR.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonActualizarTablasR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Carga.32.png"))); // NOI18N
        botonActualizarTablasR.setText("ACTUALIZAR TABLA");
        botonActualizarTablasR.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonActualizarTablasR.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonActualizarTablasR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonActualizarTablasRActionPerformed(evt);
            }
        });
        jPanel16.add(botonActualizarTablasR, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 20, 240, 40));

        jPanel6.add(jPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 300, 560, 70));

        Menu.addTab("4", jPanel6);

        jPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel17.setBackground(new java.awt.Color(20, 114, 255));
        jPanel17.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tituloCliente1.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        tituloCliente1.setForeground(new java.awt.Color(255, 255, 255));
        tituloCliente1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Lupa.32.png"))); // NOI18N
        tituloCliente1.setText("INGRESE EL DNI DEL USUARIO A BUSCAR");
        jPanel17.add(tituloCliente1, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 50, 510, -1));

        jPanel13.add(jPanel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1200, 140));

        dniAdmin.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel13.add(dniAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 260, 180, 30));

        nomAdmin.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel13.add(nomAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 310, 180, 30));

        apeAdmin.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel13.add(apeAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 360, 180, 30));

        jLabel34.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel34.setText("APELLIDO");
        jPanel13.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 370, -1, 20));

        jLabel35.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel35.setText("NOMBRE");
        jPanel13.add(jLabel35, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 320, -1, 20));

        jLabel36.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel36.setText("DNI");
        jPanel13.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 270, -1, 20));

        jPanel18.setBackground(new java.awt.Color(20, 114, 255));
        jPanel18.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel13.add(jPanel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 600, 1190, 30));

        botonEditarTelAdmin.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonEditarTelAdmin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Editar.32.png"))); // NOI18N
        botonEditarTelAdmin.setText("TELEFONO");
        botonEditarTelAdmin.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonEditarTelAdmin.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonEditarTelAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonEditarTelAdminActionPerformed(evt);
            }
        });
        jPanel13.add(botonEditarTelAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 410, 180, 40));

        botonEditarContraAdmin.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonEditarContraAdmin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Editar.32.png"))); // NOI18N
        botonEditarContraAdmin.setText("CONTRASEÑA");
        botonEditarContraAdmin.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonEditarContraAdmin.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonEditarContraAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonEditarContraAdminActionPerformed(evt);
            }
        });
        jPanel13.add(botonEditarContraAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 470, 180, 40));

        botonBuscarAdmin.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonBuscarAdmin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Lupa.32.png"))); // NOI18N
        botonBuscarAdmin.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonBuscarAdmin.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonBuscarAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonBuscarAdminActionPerformed(evt);
            }
        });
        jPanel13.add(botonBuscarAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 260, 50, 40));

        telAdmin.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel13.add(telAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 460, 180, 30));

        jLabel40.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel40.setText("TELEFONO");
        jPanel13.add(jLabel40, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 470, -1, 20));

        jLabel41.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel41.setText("CORREO");
        jPanel13.add(jLabel41, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 420, -1, 20));

        correoAdmin.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel13.add(correoAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 410, 180, 30));

        botonEditarCorreoAdmin.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonEditarCorreoAdmin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Editar.32.png"))); // NOI18N
        botonEditarCorreoAdmin.setText("CORREO");
        botonEditarCorreoAdmin.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonEditarCorreoAdmin.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonEditarCorreoAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonEditarCorreoAdminActionPerformed(evt);
            }
        });
        jPanel13.add(botonEditarCorreoAdmin, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 350, 180, 40));

        Menu.addTab("5", jPanel13);

        add(Menu, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 60, 1190, 660));
    }// </editor-fold>//GEN-END:initComponents

    private boolean ValidarDatosCliente(String nombre, String apellido, String dni, String correo, String telefono){
        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty() || correo.isEmpty() || telefono.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.", "Campos incompletos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            JOptionPane.showMessageDialog(null, "Nombre del cliente solo debe contener letras.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!apellido.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            JOptionPane.showMessageDialog(null, "Apellido del cliente solo debe contener letras.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!dni.matches("^[0-9]{8}$")) {
            JOptionPane.showMessageDialog(null, "DNI debe tener exactamente 8 números.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(null, "Formato de correo no válido.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!telefono.matches("^[0-9]{10}$")) {
            JOptionPane.showMessageDialog(null, "Teléfono debe tener exactamente 10 números.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private boolean ValidarDatosAcom(String nombre, String apellido, String dni) {
        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.", "Campos incompletos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$") || !apellido.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            JOptionPane.showMessageDialog(null, "Nombre y Apellido solo deben contener letras.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!dni.matches("^[0-9]{8}$")) {
            JOptionPane.showMessageDialog(null, "DNI debe tener exactamente 8 números.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
       
    private void botonSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonSalirActionPerformed
        System.exit(0);
    }//GEN-LAST:event_botonSalirActionPerformed

    private void botonPantallaTablasClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonPantallaTablasClientesActionPerformed
        Menu.setSelectedIndex(0);
    }//GEN-LAST:event_botonPantallaTablasClientesActionPerformed

    private void botonRestablecerBusquedaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonRestablecerBusquedaActionPerformed
        // Variables Cliente
        dniCliente2.setText("");
        nomCliente2.setText("");
        apCliente2.setText("");
        correoCliente2.setText("");
        telefonoCliente2.setText("");
        estadoCliente2.setText("");
        // VAriables Acom
        dniAcom2.setText("");
        nomAcom2.setText("");
        apAcom3.setText("");
        numCliente3.setText("");
        estadoAcom3.setText("");
        // Cuadro de opciones de busqueda
        ventanaBuscarCliente.doClick();
    }//GEN-LAST:event_botonRestablecerBusquedaActionPerformed

    private void botonBuscarAcomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonBuscarAcomActionPerformed
        String aux = dniAcom2.getText().trim();
        Acompaniante a = gA1.buscarDniAcom(aux);
        if (a != null){
            nomAcom2.setText(a.getNombre());
            apAcom3.setText(a.getApellido());
            numCliente3.setText(String.valueOf(a.getidCliente()));
            estadoAcom3.setText(a.isActivo()? "activo" : "inactivo");
            JOptionPane.showMessageDialog(null,"Acompañante encontrado.","Busqueda del Acompañante",JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null,"Debe ingresar un DNI válido.","Error de busqueda",JOptionPane.ERROR_MESSAGE);
        } 
    }//GEN-LAST:event_botonBuscarAcomActionPerformed

    private void botonIngresarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonIngresarClienteActionPerformed
        // Se obtienen los datos del cliente
        String nombreC = nomCliente1.getText().trim();
        String apellidoC = apCliente1.getText().trim();
        String dniC = dniCliente1.getText().trim();
        String correoC = correoCliente1.getText().trim();
        String telefonoC = telefonoCliente1.getText().trim();
        // Se validan los datos
        if (!ValidarDatosCliente(nombreC, apellidoC, dniC, correoC, telefonoC)) return;
        try {
            DNIC = dniC;
            gC1.agregarCliente(nombreC, apellidoC, dniC, correoC, telefonoC);
            actualizarTablaClientes();
            // Limpiar campos
            nomCliente1.setText("");
            apCliente1.setText("");
            dniCliente1.setText("");
            correoCliente1.setText("");
            telefonoCliente1.setText("");
            cargarMuchosAcom(DNIC);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error de carga de datos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_botonIngresarClienteActionPerformed

    private void cargarMuchosAcom(String aux){
        // Opcion para cargar Acompañante
        int op = JOptionPane.showConfirmDialog(null,"Cliente registrado correctamente. ¿Desea cargar acompañantes para este cliente?","Confirmación", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            diseñoVentanaAcom();
            buscarCliente(aux);
        }else{
            if (op == JOptionPane.NO_OPTION){
                ventanaAgregarCliente.doClick();
            }
        }
    }
    
    private void diseñoVentanaAcom(){
        // Titulos
        tituloCliente.setVisible(false);
        tituloAcom.setVisible(true);
        // Activar Acom
        nomAcom1.setEditable(true);
        apAcom1.setEditable(true);
        dniAcom1.setEditable(true);
        // Desactivar Cliente
        nomCliente1.setEditable(false);
        apCliente1.setEditable(false);
        dniCliente1.setEditable(false);
        correoCliente1.setEditable(false);
        telefonoCliente1.setEditable(false);
        // Boton
        botonIngresarCliente.setVisible(false);
        botonIngresarAcom.setVisible(true);
    }

    private void ventanaBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ventanaBuscarClienteActionPerformed
       String[] opciones = {"Buscar Cliente", "Buscar Acompañante", "Cancelar"};
        int seleccion = JOptionPane.showOptionDialog(null,"Seleccione una opción:","Opciones de búsqueda",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,opciones,opciones[0]);
        switch (seleccion) {
            case 0: // Buscar Cliente
                diseñoVentanaBuscarCliente();
                Menu.setSelectedIndex(2);
                break;
            case 1: // Buscar Acompañante
                diseñoVentanaBuscarAcom();
                Menu.setSelectedIndex(2);
                break;
            case 2: // Cancelar
            case JOptionPane.CLOSED_OPTION:
                break;
            default:
                System.out.println("Sin selección válida");
        }
    }//GEN-LAST:event_ventanaBuscarClienteActionPerformed

    private void diseñoVentanaBuscarCliente(){
        // variables clientes
        dniCliente2.setEditable(true);
        nomCliente2.setEditable(false);
        apCliente2.setEditable(false);
        correoCliente2.setEditable(false);
        telefonoCliente2.setEditable(false);
        estadoCliente2.setEditable(false);
        // Etiquetas de titulos
        labelBuscar.setVisible(true);
        labelBuscar1.setVisible(false);
        // variables acom
        dniAcom2.setEditable(false);
        nomAcom2.setEditable(false);
        apAcom3.setEditable(false);
        numCliente3.setEditable(false);
        estadoAcom3.setEditable(false);
        // Boton
        botonBuscarCliente.setVisible(true);
        botonBuscarAcom.setVisible(false);
    }
    
    private void diseñoVentanaBuscarAcom(){
        // variables clientes
        dniCliente2.setEditable(false);
        nomCliente2.setEditable(false);
        apCliente2.setEditable(false);
        correoCliente2.setEditable(false);
        telefonoCliente2.setEditable(false);
        estadoCliente2.setEditable(false);
        // Etiquetas de titulos
        labelBuscar.setVisible(false);
        labelBuscar1.setVisible(true);
        // variables acom
        dniAcom2.setEditable(true);
        nomAcom2.setEditable(false);
        apAcom3.setEditable(false);
        numCliente3.setEditable(false);
        estadoAcom3.setEditable(false);
        // Boton
        botonBuscarCliente.setVisible(false);
        botonBuscarAcom.setVisible(true);
    }
    
    private void ventanaAgregarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ventanaAgregarClienteActionPerformed
        Menu.setSelectedIndex(1);
        // Titulos
        tituloCliente.setVisible(true);
        tituloAcom.setVisible(false);
        // Desactivar Acom
        nomAcom1.setEditable(false);
        apAcom1.setEditable(false);
        dniAcom1.setEditable(false);
        // Activar Cliente
        nomCliente1.setEditable(true);
        apCliente1.setEditable(true);
        dniCliente1.setEditable(true);
        correoCliente1.setEditable(true);
        telefonoCliente1.setEditable(true);
        // Boton
        botonIngresarCliente.setVisible(true);
        botonIngresarAcom.setVisible(false);
        // Inicializar id
        idC = 0;
    }//GEN-LAST:event_ventanaAgregarClienteActionPerformed

    private void botonIngresarAcomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonIngresarAcomActionPerformed
        // Se obtienen los datos del Acom
        String nombreAcom = nomAcom1.getText().trim();
        String apellidoAcom = apAcom1.getText().trim();
        String dniAcom = dniAcom1.getText().trim();
        // Se valida el ingreso
        if (!ValidarDatosAcom(nombreAcom, apellidoAcom, dniAcom)) return;
        try {
            gA1.agregarAcompaniante(nombreAcom, apellidoAcom, dniAcom, idC);
            actualizarTablaAcompaniante();
            JOptionPane.showMessageDialog(null, "Acompañante registrado correctamente.", "Carga de datos", JOptionPane.INFORMATION_MESSAGE);
            nomAcom1.setText("");
            apAcom1.setText("");
            dniAcom1.setText("");
            cargarMuchosAcom(DNIC);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error de carga datos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_botonIngresarAcomActionPerformed

    private void botonBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonBuscarClienteActionPerformed
        String aux = dniCliente2.getText().trim();
        Cliente c = gC1.buscarDniCliente(aux);
        if (c != null) {
            nomCliente2.setText(c.getNombre());
            apCliente2.setText(c.getApellido());
            correoCliente2.setText(c.getEmail());
            telefonoCliente2.setText(c.getTelefono());
            estadoCliente2.setText(c.isActivo() ? "activo" : "inactivo");
            JOptionPane.showMessageDialog(null,"Cliente encontrado.","Busqueda del Cliente",JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null,"Debe ingresar un DNI válido.","Error de busqueda",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_botonBuscarClienteActionPerformed

    private void botonPantallaTablasHabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonPantallaTablasHabActionPerformed
        // Inicializar id
        idT = 0;
        diseñoVentanaTipo();
        Menu.setSelectedIndex(3);
    }//GEN-LAST:event_botonPantallaTablasHabActionPerformed

    private boolean ValidarDatosTipo(String descripcion, String precio){
        if (descripcion.isEmpty() || precio.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.", "Campos incompletos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!descripcion.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s.,-]+$")) {
            JOptionPane.showMessageDialog(null, "La descripción solo puede contener letras, espacios, comas y puntos.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!precio.matches("^[0-9]+(\\.[0-9]{1,2})?$")) {
            JOptionPane.showMessageDialog(null, "El precio debe ser un número válido (por ejemplo: 45 o 120.50).", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void cargarTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cargarTipoActionPerformed
        String tipo = seleccionTipo.getSelectedItem().toString();
        String descripcion = textoTipos.getText().trim();
        String precio = precioTipos.getText().trim();
        recomendacionCarga();
        if (!ValidarDatosTipo(descripcion, precio)) return;
        try {
            double aux = Double.parseDouble(precio);
            // Insertar tipo y obtener su ID
            idT = gT1.insertarTipo(tipo, descripcion, aux);
            // limpiar campos
            seleccionTipo.setSelectedIndex(0);
            textoTipos.setText("");
            precioTipos.setText("");
            diseñoVentanaHabitacion();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "El precio debe ser un número válido.","Error de carga datos", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(),"Error de carga datos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_cargarTipoActionPerformed

    private boolean ValidarDatosHab(String num){
        if (num.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.", "Campos incompletos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!num.matches("^[0-9]{3}?$")) {
            JOptionPane.showMessageDialog(null, "El precio debe ser un número válido (por ejemplo: 45 o 120.50).", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void botonEditarTablasCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonEditarTablasCActionPerformed
        habilitarEdicion("CLIENTES", true);
    }//GEN-LAST:event_botonEditarTablasCActionPerformed

    private void botonActualizarTablasCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonActualizarTablasCActionPerformed
        actualizarCambiosCA();
    }//GEN-LAST:event_botonActualizarTablasCActionPerformed
    
    private boolean ValidarDatosRes(String dni, String num, Date fechaIng, Date fechaSal, String monto) {
        if (dni.isEmpty() || num.isEmpty() || fechaIng == null || fechaSal == null || monto.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.", "Campos incompletos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!dni.matches("^[0-9]{8}$")) {
            JOptionPane.showMessageDialog(null, "DNI debe tener exactamente 8 números.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!num.matches("^[0-9]{3}$")) {
            JOptionPane.showMessageDialog(null, "DNI debe tener exactamente 8 números.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!monto.matches("^[0-9]+(\\.[0-9]{1,2})?$")) {
            JOptionPane.showMessageDialog(null, "El precio debe ser un número válido (por ejemplo: 45 o 120.50).", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        // Conversión a LocalDate
        LocalDate hoy = LocalDate.now();
        LocalDate ingreso = fechaIng.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate egreso = fechaSal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        // Validaciones de fecha
        if (!ingreso.isAfter(hoy)) {
            JOptionPane.showMessageDialog(this, "La fecha de ingreso debe ser posterior al día actual.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!egreso.isAfter(ingreso)) {
            JOptionPane.showMessageDialog(this, "La fecha de salida debe ser posterior a la de ingreso.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (egreso.isAfter(ingreso.plusDays(5))) {
            JOptionPane.showMessageDialog(this, "La estadía máxima permitida es de 5 días desde la fecha de ingreso.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private Date formatoFecha(Date fecha) {
        if (fecha == null) return null;
        // Formatear a yyyy-MM-dd y volver a parsear para eliminar la hora
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            String fechaStr = sdf.format(fecha); // convierte la fecha a texto sin hora
            return sdf.parse(fechaStr); // la vuelve a convertir a Date (hora = 00:00:00)
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private void botonCargaReservaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonCargaReservaActionPerformed
        idC = 0; idH = 0;
        String dniC = dniCliente3.getText().trim();
        String numH = numHabitacion1.getText().trim();
        // Elimina hora/minutos pero conserva tipo Date
        Date fechaIng = formatoFecha(dateFechaIgreso.getDate());
        Date fechaSal = formatoFecha(dateFechaSalida.getDate());
        String estado = "Reservado";
        String sena = seleccionPago.getSelectedItem().toString();
        String monto = montoSena.getText().trim();
        // Validaciones
        if(!ValidarDatosRes(dniC,numH,fechaIng,fechaSal,monto)) return;
        buscarCliente(dniC);
        if (idC == 0){
            JOptionPane.showMessageDialog(null, "Dni ingresado no tiene un cliente asociado.","Error de carga datos", JOptionPane.ERROR_MESSAGE);
            return;
        } else {
            int aux = Integer.parseInt(numH);
            buscarHabitacion(aux);
            if (idH == 0){
                JOptionPane.showMessageDialog(null, "N° de habitacion ingresado no esta registrado.","Error de carga datos", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        try{   
            double aux1 = Double.parseDouble(monto);
            gR1.agregarReserva(idC,idH,fechaIng,fechaSal,estado,sena,aux1);
            cargaTablaReservas();
            // limpiar campos
            dniCliente3.setText("");
            numHabitacion1.setText("");
            dateFechaIgreso.setDate(null);
            dateFechaSalida.setDate(null);
            seleccionPago.setSelectedIndex(0);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(null, ex.getMessage(),"Error de carga datos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_botonCargaReservaActionPerformed

    private void botonPantallaTablasResActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonPantallaTablasResActionPerformed
        Menu.setSelectedIndex(4);
    }//GEN-LAST:event_botonPantallaTablasResActionPerformed

    private void cargarHabitacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cargarHabitacionActionPerformed
        String estado = seleccionEstados.getSelectedItem().toString();
        String num = numHabitacion.getText().trim();
        if (!ValidarDatosHab(num)) return;
        try{
            int aux = Integer.parseInt(num);
            if (gH1.existeHabitacionNumero(aux)) {
                JOptionPane.showMessageDialog(null, "Ya existe una habitación con el número " + aux,"Número duplicado",JOptionPane.WARNING_MESSAGE);
                return;
            }
            gH1.insertarHabitacion(aux, estado, idT);
            cargaTablaTipoMasHab();
            // limpiar campos
            seleccionEstados.setSelectedIndex(0);
            numHabitacion.setText("");
            botonPantallaTablasHab.doClick();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(),"Error de carga datos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_cargarHabitacionActionPerformed

    private void botonEditarTablasHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonEditarTablasHActionPerformed
        habilitarEdicion("HABITACIONES", true);
    }//GEN-LAST:event_botonEditarTablasHActionPerformed

    private void botonActualizarTablasHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonActualizarTablasHActionPerformed
        actualizarCambiosTH();
    }//GEN-LAST:event_botonActualizarTablasHActionPerformed

    private void botonEditarTablasRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonEditarTablasRActionPerformed
        habilitarEdicion("RESERVAS", true);
    }//GEN-LAST:event_botonEditarTablasRActionPerformed

    private void botonActualizarTablasRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonActualizarTablasRActionPerformed
        actualizarCambiosReserva();
    }//GEN-LAST:event_botonActualizarTablasRActionPerformed

    private void botonEditarTelAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonEditarTelAdminActionPerformed
        // Inavilitar modificacion del dni
        dniAdmin.setEditable(false);
        // Ingreso nuevo correo
        String telNuevo = JOptionPane.showInputDialog("Ingrese un nuevo telefono: ");
        // Si el usuario cancela o deja vacío
        if (telNuevo == null || telNuevo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "No se ingresó ningún telefono.","Ingreso cancelado",JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Validar formato y evitar el mismo correo
        if (!validarTel(telNuevo)) return;
        // Confirmación de acción
        int opcion = JOptionPane.showConfirmDialog(null, "¿Está seguro de realizar esta acción?","Confirmar cambio",JOptionPane.OK_CANCEL_OPTION,JOptionPane.WARNING_MESSAGE);
        // Si el usuario cancela
        if (opcion != JOptionPane.OK_OPTION) {JOptionPane.showMessageDialog(null, "Acción cancelada.","Cancelado",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        // Guardar en la BD y en el objeto Administrador
        Administrador Ad = gAd.buscarDniAdmin(dniAdmin.getText().trim());
        if (Ad == null) {
            JOptionPane.showMessageDialog(null, "No se encontró el administrador.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        diseñoRestablecerAdmin();
        Ad.setTelefono(telNuevo);
        gAd.actualizarAdminBD(Ad);
        JOptionPane.showMessageDialog(null, "Correo actualizado correctamente.","Cambios guardados",JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_botonEditarTelAdminActionPerformed

    private void botonEditarContraAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonEditarContraAdminActionPerformed
        // Inavilitar modificacion del dni
        dniAdmin.setEditable(false);
        // clase lógica
        cargarAdministrador cA = new cargarAdministrador();
        // Verificar identidad
        String correo = JOptionPane.showInputDialog("Ingrese su correo para verificar su identidad:");
        String contrasena = JOptionPane.showInputDialog("Ingrese su contraseña  para verificar su identidad:");
        // Se verifica si el correo y la contraseña son correctos
        Administrador admin = cA.verificarLogin(correo, contrasena);
        if (admin != null) {
            // Pedir contraseña nueva
            String pass1 = JOptionPane.showInputDialog("Ingrese su nueva contraseña:");
            // Si cancela o no escribe nada
            if (pass1 == null || pass1.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "No se ingresó una contraseña.","Ingreso cancelado",JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Validar formato
            if (!validarContrasena(pass1)) return;
            // Confirmar contraseña
            String pass2 = JOptionPane.showInputDialog("Confirme su nueva contraseña:");
            if (pass2 == null || pass2.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Debe confirmar la contraseña.","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Verificar que coincidan
            if (!pass1.equals(pass2)) {
                JOptionPane.showMessageDialog(null, "Las contraseñas no coinciden.","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Preguntar si desea confirmar la acción
            int opcion = JOptionPane.showConfirmDialog(null, "¿Está seguro de cambiar la contraseña?","Confirmar acción",JOptionPane.OK_CANCEL_OPTION,JOptionPane.WARNING_MESSAGE
            );
            if (opcion != JOptionPane.OK_OPTION) {
                JOptionPane.showMessageDialog(null, "Acción cancelada.","Cancelado",JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // Encriptar la nueva contraseña
            String nuevaPassHash = EncriptarSHA256.encriptar(pass1);
            // Guardar en la BD y en el objeto Administrador
            Administrador Ad = gAd.buscarDniAdmin(dniAdmin.getText().trim());
            if (Ad == null) {
                JOptionPane.showMessageDialog(null, "No se encontró el administrador.","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            diseñoRestablecerAdmin();
            Ad.setContrasena(nuevaPassHash);
            gAd.actualizarAdminBD(Ad);
            JOptionPane.showMessageDialog(null, "Contraseña actualizada correctamente.","Éxito",JOptionPane.INFORMATION_MESSAGE);   
        }
    }//GEN-LAST:event_botonEditarContraAdminActionPerformed

    private void botonBuscarAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonBuscarAdminActionPerformed
        String aux = dniAdmin.getText().trim();
        Administrador Ad = gAd.buscarDniAdmin(aux);
        if (Ad != null) {
            nomAdmin.setText(Ad.getNombre());
            apeAdmin.setText(Ad.getApellido());
            correoAdmin.setText(Ad.getCorreo());
            telAdmin.setText(Ad.getTelefono());
            JOptionPane.showMessageDialog(null,"Administrador encontrado.","Busqueda del Admin",JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null,"Debe ingresar un DNI válido.","Error de busqueda",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_botonBuscarAdminActionPerformed

    private void botonEditarCorreoAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonEditarCorreoAdminActionPerformed
        // Inavilitar modificacion del dni
        dniAdmin.setEditable(false);
        // Ingreso nuevo correo
        String correoNuevo = JOptionPane.showInputDialog("Ingrese un nuevo correo: ");
        // Si el usuario cancela o deja vacío
        if (correoNuevo == null || correoNuevo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "No se ingresó ningún correo.","Ingreso cancelado",JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Validar formato y evitar el mismo correo
        if (!validarCorreo(correoNuevo)) return;
        // Confirmación de acción
        int opcion = JOptionPane.showConfirmDialog(null, "¿Está seguro de realizar esta acción?","Confirmar cambio",JOptionPane.OK_CANCEL_OPTION,JOptionPane.WARNING_MESSAGE);
        // Si el usuario cancela
        if (opcion != JOptionPane.OK_OPTION) {JOptionPane.showMessageDialog(null, "Acción cancelada.","Cancelado",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        // Guardar en la BD y en el objeto Administrador
        Administrador Ad = gAd.buscarDniAdmin(dniAdmin.getText().trim());
        if (Ad == null) {
            JOptionPane.showMessageDialog(null, "No se encontró el administrador.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        diseñoRestablecerAdmin();
        Ad.setCorreo(correoNuevo);
        gAd.actualizarAdminBD(Ad);
        JOptionPane.showMessageDialog(null, "Correo actualizado correctamente.","Cambios guardados",JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_botonEditarCorreoAdminActionPerformed

    private void botonPantallaTablasUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonPantallaTablasUsuarioActionPerformed
        diseñoVentanaBuscarAdmin();
        Menu.setSelectedIndex(5);
    }//GEN-LAST:event_botonPantallaTablasUsuarioActionPerformed
    
    private void diseñoVentanaBuscarAdmin(){
        dniAdmin.setEditable(true);
        nomAdmin.setEditable(false);
        apeAdmin.setEditable(false);
        correoAdmin.setEditable(false);
        telAdmin.setEditable(false);
    }
    
    private void diseñoRestablecerAdmin(){
        dniAdmin.setEditable(true);
        // Limpiar campos
        nomAdmin.setText("");
        apeAdmin.setText("");
        correoAdmin.setText("");
        telAdmin.setText("");
    }
    
    private boolean validarContrasena(String contraNuevo) {
        // Validación del formato del correo
        if (!contraNuevo.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]).{8,12}$")) {
            JOptionPane.showMessageDialog(null, 
                "La contraseña debe tener entre 8 y 12 caracteres,\n" +
                "al menos una letra mayúscula, una letra minúscula,\n" +
                "un número y un carácter especial.", 
                "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private boolean validarCorreo(String correoNuevo) {
        String correoActual = correoAdmin.getText().trim();
        // Compara correctamente los Strings
        if (correoNuevo.equalsIgnoreCase(correoActual)) {
            JOptionPane.showMessageDialog(null, "Está ingresando el mismo correo.","Error de Ingreso",JOptionPane.ERROR_MESSAGE);
            return false;
        }
        // Validación del formato del correo
        if (!correoNuevo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(null, "Formato de correo no válido.","Error de Ingreso",JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private boolean validarTel(String telNuevo) {
        String telActual = telAdmin.getText().trim();
        // Compara correctamente los Strings
        if (telNuevo.equalsIgnoreCase(telActual)) {
            JOptionPane.showMessageDialog(null, "Está ingresando el mismo telefono.","Error de Ingreso",JOptionPane.ERROR_MESSAGE);
            return false;
        }
        // Validación del formato del correo
        if (!telNuevo.matches("^[0-9]{10}$")) {
            JOptionPane.showMessageDialog(null, "Teléfono debe tener exactamente 10 números.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void diseñoVentanaTipo(){
        // Tipo activado
        tituloTipos.setVisible(true); // titulo
        seleccionTipo.setVisible(true);
        textoTipos.setVisible(true);
        precioTipos.setVisible(true);
        cargarTipo.setVisible(true); // boton
        // Habitacion desactivada
        tituloHabitaciones.setVisible(false); // titulo 
        seleccionEstados.setVisible(false);
        numHabitacion.setEditable(false);
        cargarHabitacion.setVisible(false); // boton
    }
    
    private void diseñoVentanaHabitacion(){
        // Tipo desactivado
        tituloTipos.setVisible(false); // titulo
        seleccionTipo.setVisible(false);
        textoTipos.setVisible(false);
        precioTipos.setVisible(false);
        cargarTipo.setVisible(false); // boton
        // Habitacion activada
        tituloHabitaciones.setVisible(true); // titulo 
        seleccionEstados.setVisible(true);
        numHabitacion.setEditable(true);
        cargarHabitacion.setVisible(true); // boton
    }
    
    private void recomendacionCarga(){
        String tipoSeleccionado = (String) seleccionTipo.getSelectedItem();
        switch (tipoSeleccionado) {
            case "Simple":{
                textoTipos.setText("Habitación individual con una cama, baño privado, TV y Wi-Fi.");
                break;
            }
            case "Doble":{
                textoTipos.setText("Habitación con cama matrimonial o dos camas individuales, baño privado y TV.");
                break;
            }
            case "Suite":{
                textoTipos.setText("Suite con sala de estar, minibar, baño con hidromasaje y TV Smart.");
                break;
            }
            case "Familiar":{
                textoTipos.setText("Habitación amplia para hasta seis personas, con frigobar, TV y dos baños privados.");
                break;
            }
        }
        
    }
    
    private void buscarCliente(String aux) {
        Cliente c = gC1.buscarDniCliente(aux);
        if (c != null) {
            idC = c.getIdCliente();
        }
    }
    
    private void buscarHabitacion(int aux){
        Habitaciones h = gH1.buscarHab(aux);
        if (h != null){
            idH = h.getIdHabitacion();
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane Menu;
    private javax.swing.JPanel Titulo;
    private javax.swing.JPanel Ventana0;
    private javax.swing.JPanel Ventana1;
    private javax.swing.JPanel Ventana2;
    private javax.swing.JTextField apAcom1;
    private javax.swing.JTextField apAcom3;
    private javax.swing.JTextField apCliente1;
    private javax.swing.JTextField apCliente2;
    private javax.swing.JTextField apeAdmin;
    private javax.swing.JButton botonActualizarTablasC;
    private javax.swing.JButton botonActualizarTablasH;
    private javax.swing.JButton botonActualizarTablasR;
    private javax.swing.JButton botonBuscarAcom;
    private javax.swing.JButton botonBuscarAdmin;
    private javax.swing.JButton botonBuscarCliente;
    private javax.swing.JButton botonCargaReserva;
    private javax.swing.JButton botonEditarContraAdmin;
    private javax.swing.JButton botonEditarCorreoAdmin;
    private javax.swing.JButton botonEditarTablasC;
    private javax.swing.JButton botonEditarTablasH;
    private javax.swing.JButton botonEditarTablasR;
    private javax.swing.JButton botonEditarTelAdmin;
    private javax.swing.JButton botonIngresarAcom;
    private javax.swing.JButton botonIngresarCliente;
    private javax.swing.JButton botonPantallaTablasClientes;
    private javax.swing.JButton botonPantallaTablasHab;
    private javax.swing.JButton botonPantallaTablasRes;
    private javax.swing.JButton botonPantallaTablasUsuario;
    private javax.swing.JButton botonRestablecerBusqueda;
    private javax.swing.JButton botonSalir;
    private javax.swing.JButton cargarHabitacion;
    private javax.swing.JButton cargarTipo;
    private javax.swing.JTextField correoAdmin;
    private javax.swing.JTextField correoCliente1;
    private javax.swing.JTextField correoCliente2;
    private com.toedter.calendar.JDateChooser dateFechaIgreso;
    private com.toedter.calendar.JDateChooser dateFechaSalida;
    private javax.swing.JTextField dniAcom1;
    private javax.swing.JTextField dniAcom2;
    private javax.swing.JTextField dniAdmin;
    private javax.swing.JTextField dniCliente1;
    private javax.swing.JTextField dniCliente2;
    private javax.swing.JTextField dniCliente3;
    private javax.swing.JTextField estadoAcom3;
    private javax.swing.JTextField estadoCliente2;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JLabel labelBuscar;
    private javax.swing.JLabel labelBuscar1;
    private javax.swing.JPanel menuHotel;
    private javax.swing.JTextField montoSena;
    private javax.swing.JTextField nomAcom1;
    private javax.swing.JTextField nomAcom2;
    private javax.swing.JTextField nomAdmin;
    private javax.swing.JTextField nomCliente1;
    private javax.swing.JTextField nomCliente2;
    private javax.swing.JTextField numCliente3;
    private javax.swing.JTextField numHabitacion;
    private javax.swing.JTextField numHabitacion1;
    private javax.swing.JTextField precioTipos;
    private javax.swing.JComboBox<String> seleccionEstados;
    private javax.swing.JComboBox<String> seleccionPago;
    private javax.swing.JComboBox<String> seleccionTipo;
    private javax.swing.JTable tablaAcompaniante;
    private javax.swing.JTable tablaClientes;
    private javax.swing.JTable tablaReserva;
    private javax.swing.JTable tablaTiposHab;
    private javax.swing.JTextField telAdmin;
    private javax.swing.JTextField telefonoCliente1;
    private javax.swing.JTextField telefonoCliente2;
    private javax.swing.JTextArea textoTipos;
    private javax.swing.JLabel tituloAcom;
    private javax.swing.JLabel tituloCliente;
    private javax.swing.JLabel tituloCliente1;
    private javax.swing.JLabel tituloHabitaciones;
    private javax.swing.JLabel tituloTipos;
    private javax.swing.JLabel tituloTipos1;
    private javax.swing.JButton ventanaAgregarCliente;
    private javax.swing.JButton ventanaBuscarCliente;
    // End of variables declaration//GEN-END:variables
}
