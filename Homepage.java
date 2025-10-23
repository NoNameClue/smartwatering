package smartwatering;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Homepage extends JPanel { 

    private MainApplicationFrame parentFrame;
    private JLabel header;
    private JButton btnMonitor, btnSettings, btnExit;

    public Homepage(MainApplicationFrame parent) {
        this.parentFrame = parent;
        
        setLayout(new BorderLayout(20, 20)); 
        setBorder(new EmptyBorder(50, 50, 50, 50));

        // --- Title Section (NORTH) ---
        header = new JLabel("Welcome to the Smart Pechay System", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(header, BorderLayout.NORTH);

        // --- Control Panel (CENTER) ---
        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.CENTER);

        applyTheme();
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 0, 15, 0); 
        gbc.gridx = 0;

        Dimension buttonSize = new Dimension(300, 50);

        btnMonitor = new JButton("🌱 Start Monitoring Dashboard");
        btnMonitor.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnMonitor.setPreferredSize(buttonSize);
        btnMonitor.setForeground(Color.WHITE);
        btnMonitor.setFocusPainted(false);
        panel.add(btnMonitor, gbc);

        btnSettings = new JButton("⚙️ Application Settings");
        btnSettings.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnSettings.setPreferredSize(buttonSize);
        btnSettings.setForeground(Color.WHITE);
        btnSettings.setFocusPainted(false);
        gbc.gridy = 1;
        panel.add(btnSettings, gbc);

        btnExit = new JButton("❌ Close All Apps");
        btnExit.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnExit.setPreferredSize(buttonSize);
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false);
        gbc.gridy = 2;
        panel.add(btnExit, gbc);

        setupActions();
        return panel;
    }

    private void setupActions() {
        btnMonitor.addActionListener(e -> {
            parentFrame.showPanel(MainApplicationFrame.SENSOR_SELECT_PANEL);
        });

        btnSettings.addActionListener(e -> {
            parentFrame.showPanel(MainApplicationFrame.SETTINGS_PANEL);
        });

        btnExit.addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit the entire application?",
                "Confirm Exit", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (response == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }
    
    /** Applies the current application theme. */
    public void applyTheme() {
        Color bgColor = ThemeManager.getBackgroundColor();
        Color titleColor = ThemeManager.getTitleColor();

        setBackground(bgColor);
        header.setForeground(titleColor);
        
        Component centerComponent = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (centerComponent instanceof JPanel) {
            ((JPanel) centerComponent).setBackground(bgColor);
        }

        btnMonitor.setBackground(new Color(60, 179, 113));
        btnSettings.setBackground(new Color(70, 130, 180));
        btnExit.setBackground(new Color(255, 99, 71));
    }
}