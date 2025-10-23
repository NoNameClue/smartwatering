package smartwatering;

import javax.swing.*;
import java.awt.*;

public class MainApplicationFrame extends JFrame {

    private JPanel cardPanel;
    private CardLayout cardLayout;

    // Static keys for CardLayout navigation
    public static final String HOME_PANEL = "Home";
    public static final String SENSOR_SELECT_PANEL = "SensorSelect";
    public static final String DASHBOARD_PANEL = "Dashboard";
    public static final String SETTINGS_PANEL = "Settings"; 
    public static final String LOGS_PANEL = "Logs";
    
    // Store panel instances
    private Homepage homepagePanel;
    private SensorSelection sensorSelectionPanel; 
    private Settings settingsPanel; 
    private SmartPechayFarming dashboardPanel; 
    private DataLogs dataLogsPanel; 

    public MainApplicationFrame() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Fallback
        }

        setTitle("Smart Pechay Farming System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // 1. Initialize and Add Panels: Pass 'this'
        homepagePanel = new Homepage(this);
        cardPanel.add(homepagePanel, HOME_PANEL);
        
        sensorSelectionPanel = new SensorSelection(this);
        cardPanel.add(sensorSelectionPanel, SENSOR_SELECT_PANEL);
        
        settingsPanel = new Settings(this);
        cardPanel.add(settingsPanel, SETTINGS_PANEL);

        // 2. Initialize Dynamic Panels
        dashboardPanel = new SmartPechayFarming(this, "N/A");
        cardPanel.add(dashboardPanel, DASHBOARD_PANEL);
        
        dataLogsPanel = new DataLogs(this, "N/A");
        cardPanel.add(dataLogsPanel, LOGS_PANEL);

        add(cardPanel);

        showPanel(HOME_PANEL);
        
        pack();
        setMinimumSize(new Dimension(650, 600));
        setLocationRelativeTo(null);
    }
    
    // --- Public Navigation Methods ---

    public void showPanel(String panelName) {
        cardLayout.show(cardPanel, panelName);
    }
    
    public void launchDashboard(String sensorID) {
        dashboardPanel.initializeDashboard(sensorID);
        showPanel(DASHBOARD_PANEL);
    }
    
    public void launchDataLogs(String sensorID) {
        dashboardPanel.pauseMonitoring();
        dataLogsPanel.loadLogs(sensorID);
        showPanel(LOGS_PANEL);
    }
    
    /** * Corrected Method: Applies theme to all known panels.
     * We don't need to check the current layout component, 
     * just call applyTheme on all panels that implement it.
     */
    public void applyThemeToAll() {
        // Apply theme to static panels
        homepagePanel.applyTheme();
        sensorSelectionPanel.applyTheme();
        settingsPanel.applyTheme();
        
        // Apply theme to dynamic panels using their specific methods
        dashboardPanel.applyTheme(dashboardPanel.title, dashboardPanel.dataPanel, dashboardPanel.controlPanel);
        dataLogsPanel.applyTheme();

        // Refresh the UI to immediately show changes
        SwingUtilities.updateComponentTreeUI(this);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApplicationFrame().setVisible(true));
    }
}