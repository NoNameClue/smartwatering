package smartwatering;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Random;
import smartwatering.ThemeManager.Theme;

public class SensorSelection extends JPanel { 

    private MainApplicationFrame parentFrame;
    private JLabel header;
    private JList<Sensor> sensorList;
    private JButton btnMonitorSelected;
    private JButton btnBack;
    private JScrollPane listScrollPane; 

    // --- Inner Class for Sensor Data ---
    private static class Sensor {
        final String id;
        final String name;
        final boolean isConnected;

        Sensor(String id, String name, boolean isConnected) {
            this.id = id;
            this.name = name;
            this.isConnected = isConnected;
        }

        // Display text for the JList
        @Override
        public String toString() {
            String status = isConnected ? "CONNECTED" : "DISCONNECTED";
            return name + " (" + status + ")";
        }
    }
    
    // --- Custom Cell Renderer for Color Coding ---
    private class SensorListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
                                                      boolean isSelected, boolean cellHasFocus) {
            
            // Get the default renderer component (handles text and selection background)
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Sensor) {
                Sensor sensor = (Sensor) value;
                
                // Set the main text
                label.setText(sensor.name);
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                // Create a secondary status label to append
                JLabel statusLabel = new JLabel(sensor.isConnected ? " [CONNECTED]" : " [DISCONNECTED]");
                statusLabel.setFont(label.getFont().deriveFont(Font.BOLD, 14f));

                if (sensor.isConnected) {
                    statusLabel.setForeground(new Color(0, 150, 0)); // Dark Green
                } else {
                    statusLabel.setForeground(new Color(200, 50, 50)); // Dark Red
                }

                // Use HTML to combine the name and the colored status text
                String htmlText = "<html>" + 
                                  sensor.name + 
                                  "<span style='font-weight:bold; color: rgb(" + statusLabel.getForeground().getRed() + "," + statusLabel.getForeground().getGreen() + "," + statusLabel.getForeground().getBlue() + ");'>" +
                                  statusLabel.getText() + 
                                  "</span></html>";
                label.setText(htmlText);
                
                // Ensure text color matches theme unless selected
                if (!isSelected) {
                    label.setForeground(ThemeManager.getTextColor());
                } else {
                    label.setForeground(Color.WHITE);
                }
            }
            return label;
        }
    }
    
    // Initializing the sensors with randomized connection status
    private final Sensor[] availableSensors = generateInitialSensorData();

    private Sensor[] generateInitialSensorData() {
        Random rand = new Random();
        return new Sensor[]{
            new Sensor("Bed1", "Pechay Bed 1 (Soil Sensor A)", rand.nextBoolean()),
            new Sensor("Bed2", "Pechay Bed 2 (Soil Sensor B)", true), // Force Bed 2 to be connected
            new Sensor("Reservoir", "Water Reservoir Monitor (Level Sensor)", rand.nextBoolean())
        };
    }

    public SensorSelection(MainApplicationFrame parent) {
        this.parentFrame = parent;

        initializeUI();
        applyTheme();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // --- Header (NORTH) ---
        header = new JLabel("Choose Sensor (Check Connection Status)", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(header, BorderLayout.NORTH);

        // --- Sensor List (CENTER) ---
        sensorList = new JList<>(availableSensors);
        sensorList.setFont(new Font("SansSerif", Font.PLAIN, 16));
        sensorList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sensorList.setSelectedIndex(0);
        
        // Assign the custom renderer
        sensorList.setCellRenderer(new SensorListRenderer());

        listScrollPane = new JScrollPane(sensorList); 
        
        listScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(173, 216, 230), 2),
                "Available Sensors and Status", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), ThemeManager.getTitleColor()));

        add(listScrollPane, BorderLayout.CENTER);

        // --- Buttons (SOUTH) ---
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        
        btnBack = new JButton("◀ Back to Home");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> parentFrame.showPanel(MainApplicationFrame.HOME_PANEL));

        btnMonitorSelected = new JButton("Start Monitoring Selected Sensor ▶");
        btnMonitorSelected.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnMonitorSelected.setForeground(Color.WHITE);
        btnMonitorSelected.setFocusPainted(false);
        btnMonitorSelected.addActionListener(e -> launchDashboard());

        buttonPanel.add(btnBack);
        buttonPanel.add(btnMonitorSelected);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void launchDashboard() {
        Sensor selectedSensor = sensorList.getSelectedValue();
        if (selectedSensor == null) {
            JOptionPane.showMessageDialog(this, "Please select a sensor to monitor.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // CHECK CONNECTION STATUS
        if (!selectedSensor.isConnected) {
            JOptionPane.showMessageDialog(this, 
                "Cannot start monitoring. Sensor '" + selectedSensor.name + "' is currently DISCONNECTED.\nCheck your hardware setup.", 
                "Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        parentFrame.launchDashboard(selectedSensor.name);
    }

    /** Applies the current application theme. */
    public void applyTheme() {
        Color bgColor = ThemeManager.getBackgroundColor();
        Color panelColor = ThemeManager.getPanelColor();
        Color titleColor = ThemeManager.getTitleColor();
        
        setBackground(bgColor);
        header.setForeground(titleColor);

        // List styling
        sensorList.setBackground(panelColor);
        // Do NOT set list foreground here, it is handled by the custom renderer
        sensorList.setSelectionBackground(new Color(70, 130, 180));
        // Do NOT set selection foreground here, it is handled by the custom renderer

        // ScrollPane border and title
        if (listScrollPane != null && listScrollPane.getBorder() instanceof TitledBorder) {
            TitledBorder border = (TitledBorder) listScrollPane.getBorder();
            border.setTitleColor(titleColor);
            border.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme() == Theme.DARK ? 
                                                            new Color(90, 90, 100) : new Color(173, 216, 230), 2));
        }
        
        // Button panel background (SOUTH)
        LayoutManager lm = getLayout();
        if (lm instanceof BorderLayout) {
             Component southComponent = ((BorderLayout) lm).getLayoutComponent(BorderLayout.SOUTH);
             if (southComponent instanceof JPanel) {
                 southComponent.setBackground(bgColor);
             }
        }
        
        btnBack.setBackground(new Color(105, 105, 105));
        btnMonitorSelected.setBackground(new Color(60, 179, 113));
    }
}