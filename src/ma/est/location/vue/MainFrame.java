package ma.est.location.vue;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Gestion Location de Voitures");
        setSize(450, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(new JLabel("Interface Swing prete", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}