package Ventana;

import Entidades.Administrador;
import Logica.cargarAdministrador;

import baseDatos.Conexion;

import javax.swing.JOptionPane;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Registro extends javax.swing.JPanel {
    private DefaultTableModel mt;
    private boolean contrasenaVisible = false;
    private cargarAdministrador gAd;
    
    public Registro() {
        initComponents();
        gAd = new cargarAdministrador();
        gAd.cargarDesdeBD();
        // Crea el modelo y lo asocia a la tabla
        inicializarModelos();
        // Cargar datos desde la base de datos
        inicioSesion();
    }
    
    private void inicializarModelos() {
        mt = new DefaultTableModel(new Object[]{"FECHA INGRESO", "HORA INGRESO", "NOMBRE ADMIN", "CORREO"}, 0);
        tablaInicioAdmin.setModel(mt);
    }
    
    private void inicioSesion() {
        mt.setRowCount(0); // Limpia la tabla antes de cargar
        String sql = "SELECT I.fechaIngreso, I.horaIngreso, A.nombre, A.correo FROM ADMINISTRADOR A "
                + "INNER JOIN INICIOS_SESION I ON A.idAdmin = I.Admin_id";
        try (Connection conn = Conexion.conectar();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mt.addRow(new Object[]{
                    rs.getString("fechaIngreso"),
                    rs.getString("horaIngreso"),
                    rs.getString("nombre"),
                    rs.getString("correo")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos desde la base: " + e.getMessage(),"Error SQL",JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Titulo = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        Menu = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        inicioCorreo = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        botonIniciar = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        botonIrRegistrarse = new javax.swing.JButton();
        inicioContrasena = new javax.swing.JPasswordField();
        botonMostarContra = new javax.swing.JButton();
        botonVolverIniciar3 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        regNombre = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        regApellido = new javax.swing.JTextField();
        botonVolverIniciar1 = new javax.swing.JButton();
        botonRegistrarse = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        regDNI = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        regCorreo = new javax.swing.JTextField();
        regContrasena = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        regTelefono = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        botonVolverIniciar2 = new javax.swing.JButton();
        jScrollPane7 = new javax.swing.JScrollPane();
        tablaInicioAdmin = new javax.swing.JTable();
        jLabel21 = new javax.swing.JLabel();

        setName(""); // NOI18N
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        Titulo.setBackground(new java.awt.Color(20, 114, 255));
        Titulo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Elephant", 1, 24)); // NOI18N
        jLabel3.setText("INICIO DE SESIÓN");
        Titulo.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 0, 290, 50));

        add(Titulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(-10, 0, 500, 50));

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel13.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel13.setText("CORREO");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 190, -1, 20));

        inicioCorreo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel1.add(inicioCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 230, 310, 30));

        jLabel14.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel14.setText("CONTRASEÑA");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 290, -1, 20));

        botonIniciar.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonIniciar.setText("INICIAR SESION");
        botonIniciar.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonIniciar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonIniciar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonIniciarActionPerformed(evt);
            }
        });
        jPanel1.add(botonIniciar, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 410, 150, 40));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Inicio.128.png"))); // NOI18N
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 30, -1, -1));

        botonIrRegistrarse.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonIrRegistrarse.setText("REGISTRARSE");
        botonIrRegistrarse.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonIrRegistrarse.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonIrRegistrarse.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonIrRegistrarseActionPerformed(evt);
            }
        });
        jPanel1.add(botonIrRegistrarse, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 460, 150, 40));
        jPanel1.add(inicioContrasena, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 330, 310, 30));

        botonMostarContra.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonMostarContra.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Ver.32.png"))); // NOI18N
        botonMostarContra.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonMostarContra.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonMostarContra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonMostarContraActionPerformed(evt);
            }
        });
        jPanel1.add(botonMostarContra, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 320, 50, 40));

        botonVolverIniciar3.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonVolverIniciar3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Inicios.32.png"))); // NOI18N
        botonVolverIniciar3.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonVolverIniciar3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonVolverIniciar3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonVolverIniciar3ActionPerformed(evt);
            }
        });
        jPanel1.add(botonVolverIniciar3, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 410, 50, 40));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 475, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 532, Short.MAX_VALUE)
        );

        Menu.addTab("0", jPanel2);

        jPanel4.setBackground(new java.awt.Color(51, 153, 255));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel15.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel15.setText("NOMBRE");
        jPanel4.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 30, -1, 20));

        regNombre.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel4.add(regNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 60, 340, 30));

        jLabel16.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel16.setText("APELLIDO");
        jPanel4.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 100, -1, 20));

        regApellido.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel4.add(regApellido, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 130, 340, 30));

        botonVolverIniciar1.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonVolverIniciar1.setText("VOLVER");
        botonVolverIniciar1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonVolverIniciar1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonVolverIniciar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonVolverIniciar1ActionPerformed(evt);
            }
        });
        jPanel4.add(botonVolverIniciar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 470, 150, 40));

        botonRegistrarse.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonRegistrarse.setText("REGISTRARSE");
        botonRegistrarse.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonRegistrarse.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonRegistrarse.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonRegistrarseActionPerformed(evt);
            }
        });
        jPanel4.add(botonRegistrarse, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 470, 150, 40));

        jLabel17.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel17.setText("DNI");
        jPanel4.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 170, -1, 20));

        regDNI.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel4.add(regDNI, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 200, 340, 30));

        jLabel18.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel18.setText("CORREO");
        jPanel4.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 240, -1, 20));

        regCorreo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel4.add(regCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 270, 340, 30));

        regContrasena.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel4.add(regContrasena, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 410, 340, 30));

        jLabel19.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel19.setText("CONTRASEÑA");
        jPanel4.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 380, -1, 20));

        regTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jPanel4.add(regTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 340, 340, 30));

        jLabel20.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel20.setText("TELEFONO");
        jPanel4.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 310, -1, 20));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 473, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, 532, Short.MAX_VALUE)
        );

        Menu.addTab("1", jPanel3);

        jPanel6.setBackground(new java.awt.Color(51, 153, 255));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        botonVolverIniciar2.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        botonVolverIniciar2.setText("VOLVER");
        botonVolverIniciar2.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        botonVolverIniciar2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonVolverIniciar2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                botonVolverIniciar2ActionPerformed(evt);
            }
        });
        jPanel6.add(botonVolverIniciar2, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 430, 150, 40));

        tablaInicioAdmin.setBackground(new java.awt.Color(204, 204, 204));
        tablaInicioAdmin.setFont(new java.awt.Font("Cambria", 1, 14)); // NOI18N
        tablaInicioAdmin.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane7.setViewportView(tablaInicioAdmin);

        jPanel6.add(jScrollPane7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 460, 290));

        jLabel21.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        jLabel21.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Menu/Imagenes/A_Cliente.32.png"))); // NOI18N
        jLabel21.setText("REGISTROS DE SESIÓN");
        jPanel6.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, 30));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, 532, Short.MAX_VALUE)
        );

        Menu.addTab("2", jPanel5);

        add(Menu, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 10, 480, 560));
    }// </editor-fold>//GEN-END:initComponents

    private void botonIniciarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonIniciarActionPerformed
        // Se obtienen los datos
        String correo = inicioCorreo.getText().trim();
        String contrasena = inicioContrasena.getText().trim();
        // Se validan los datos
        if (!ValidarDatosSesion(correo, contrasena)) return;
        // clase lógica
        cargarAdministrador cA = new cargarAdministrador();
        // Se verifica si el correo y la contraseña son correctos
        Administrador admin = cA.verificarLogin(correo, contrasena);
        if (admin != null) {
            cA.registrarInicioSesion(admin.getIdAdmin());
            // Limpiar campos
            inicioCorreo.setText("");
            inicioContrasena.setText("");
            JOptionPane.showMessageDialog(null, "Inicio de sesión exitoso. ¡Bienvenido " + admin.getNombre() + "!");
            // Cerrar la ventana actual
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            frame.dispose();
            // Abrir la ventana principal
            JFrame ventana = new JFrame("Hotel Catalinas");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setSize(1380, 750); // Tamaño fijo: ancho 1300, alto 700
            ventana.setLocationRelativeTo(null); // Centra la ventana
            ventana.setContentPane(new Visual()); // Tu JPanel principal
            ventana.setResizable(false); // Deshabilita el cambio de tamaño
            ventana.setVisible(true); // Muestra la ventana
        } else {
            JOptionPane.showMessageDialog(null, "Correo o contraseña incorrectos o usuario inactivo.", "Error de ingreso", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_botonIniciarActionPerformed

    private void botonVolverIniciar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonVolverIniciar1ActionPerformed
        Menu.setSelectedIndex(0);
    }//GEN-LAST:event_botonVolverIniciar1ActionPerformed

    private void botonIrRegistrarseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonIrRegistrarseActionPerformed
        Menu.setSelectedIndex(1);
    }//GEN-LAST:event_botonIrRegistrarseActionPerformed

    private void botonRegistrarseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonRegistrarseActionPerformed
        // Se obtienen los datos
        String nombre = regNombre.getText().trim(); 
        String apellido = regApellido.getText().trim(); 
        String dni = regDNI.getText().trim();    
        String correo = regCorreo.getText().trim();
        String telefono = regTelefono.getText().trim();
        String contrasena = regContrasena.getText().trim();
        // Se validan los datos
        if (!ValidarDatosRegistro(nombre, apellido, dni, correo, telefono , contrasena)) return;
        try {
            gAd.agregarAdmin(nombre, apellido, dni, correo, telefono, contrasena);
            JOptionPane.showMessageDialog(null, "Administrador registrado correctamente.");
            // Limpiar campos
            regNombre.setText("");
            regApellido.setText("");   
            regDNI.setText("");   
            regCorreo.setText("");    
            regTelefono.setText("");   
            regContrasena.setText("");  
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error de carga de datos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_botonRegistrarseActionPerformed

    private void botonMostarContraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonMostarContraActionPerformed
        if (contrasenaVisible) {
            // Ocultar contraseña
            inicioContrasena.setEchoChar('•');
            botonMostarContra.setIcon(new ImageIcon(getClass().getResource("/Menu/imagenes/A_Ver.32.png")));
            contrasenaVisible = false;
        } else {
            // Mostrar contraseña
            inicioContrasena.setEchoChar((char) 0);
            botonMostarContra.setIcon(new ImageIcon(getClass().getResource("/Menu/imagenes/A_Nover.32.png")));
            contrasenaVisible = true;
        }
    }//GEN-LAST:event_botonMostarContraActionPerformed

    private void botonVolverIniciar2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonVolverIniciar2ActionPerformed
        Menu.setSelectedIndex(0);
    }//GEN-LAST:event_botonVolverIniciar2ActionPerformed

    private void botonVolverIniciar3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonVolverIniciar3ActionPerformed
        Menu.setSelectedIndex(2);
    }//GEN-LAST:event_botonVolverIniciar3ActionPerformed

    private boolean ValidarDatosRegistro(String nombre, String apellido, String dni, String correo, String telefono, String contrasena){
        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty() || correo.isEmpty() || telefono.isEmpty() || contrasena.isEmpty()) {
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
        if (!contrasena.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]).{8,12}$")) {
            JOptionPane.showMessageDialog(null, 
                "La contraseña debe tener entre 8 y 12 caracteres,\n" +
                "al menos una letra mayúscula, una letra minúscula,\n" +
                "un número y un carácter especial.", 
                "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private boolean ValidarDatosSesion(String correo, String contrasena){
        if (contrasena.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.", "Campos incompletos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(null, "Formato de correo no válido.", "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!contrasena.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]).{8,12}$")) {
            JOptionPane.showMessageDialog(null, 
                "La contraseña debe tener entre 8 y 12 caracteres,\n" +
                "al menos una letra mayúscula, una letra minúscula,\n" +
                "un número y un carácter especial.", 
                "Error de Ingreso", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane Menu;
    private javax.swing.JPanel Titulo;
    private javax.swing.JButton botonIniciar;
    private javax.swing.JButton botonIrRegistrarse;
    private javax.swing.JButton botonMostarContra;
    private javax.swing.JButton botonRegistrarse;
    private javax.swing.JButton botonVolverIniciar1;
    private javax.swing.JButton botonVolverIniciar2;
    private javax.swing.JButton botonVolverIniciar3;
    private javax.swing.JPasswordField inicioContrasena;
    private javax.swing.JTextField inicioCorreo;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JTextField regApellido;
    private javax.swing.JTextField regContrasena;
    private javax.swing.JTextField regCorreo;
    private javax.swing.JTextField regDNI;
    private javax.swing.JTextField regNombre;
    private javax.swing.JTextField regTelefono;
    private javax.swing.JTable tablaInicioAdmin;
    // End of variables declaration//GEN-END:variables
}
