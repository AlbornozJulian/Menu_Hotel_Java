package Principal;

import Ventana.Registro;
import javax.swing.*;

public class main {
    public static void main(String[] args) {
        
       SwingUtilities.invokeLater(() -> {
            JFrame ventanaLogin = new JFrame("Inicio de sesión - Hotel Catalinas");
            ventanaLogin.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventanaLogin.setSize(480, 600);
            ventanaLogin.setLocationRelativeTo(null);
            ventanaLogin.setResizable(false);
            ventanaLogin.setContentPane(new Registro());
            ventanaLogin.setResizable(false); // Deshabilita el cambio de tamaño
            ventanaLogin.setVisible(true); // Muestra la ventana

        });
    }
}