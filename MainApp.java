package smartwatering;

import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        // Launch the Homepage frame
        SwingUtilities.invokeLater(() -> {
            Homepage homepage = new Homepage();
            homepage.setVisible(true);
        });
    }
}