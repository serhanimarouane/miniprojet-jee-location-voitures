package ma.est.location;

import javax.swing.SwingUtilities;
import ma.est.location.vue.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}