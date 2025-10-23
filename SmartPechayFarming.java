package smartwatering;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Random;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import smartwatering.ThemeManager.Theme;

public class SmartPechayFarming extends JPanel { 

    private MainApplicationFrame parentFrame;
    private JLabel lblMoisture, lblHumidity, lblStatus;
    private JButton btnStart, btnStop, btnBack, btnLogs; 
    private JProgressBar moistureBar, humidityBar, temperatureBar;
    private JLabel lblTemperature;
    public JLabel title; // Public for theme access from MainFrame
    public JPanel dataPanel; // Public for theme access from MainFrame
    public JPanel controlPanel; // Public for theme access from MainFrame
    
    private Timer timer;
    private Connection conn;
    
    private String currentSensorID; 

    public SmartPechayFarming(MainApplicationFrame parent, String initialSensorID) {
        this.parentFrame = parent; 
        this.currentSensorID = initialSensorID;
        
        setLayout(new BorderLayout(15, 15)); 
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        title = new JLabel("Dashboard", SwingConstants.CENTER); 
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        dataPanel = createDataPanel();
        add(dataPanel, BorderLayout.CENTER);

        controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);

        connectDatabase();
        setupTimerAndActions();
        
        // Initial theme application
        applyTheme(title, dataPanel, controlPanel);
    }
    
    public void initializeDashboard(String sensorID) {
        this.currentSensorID = sensorID;
        title.setText("Dashboard for: " + currentSensorID);
        
        lblStatus.setText("System Status: STOPPED");
        lblStatus.setForeground(Color.RED);
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        
        lblMoisture.setText("-- %");
        lblHumidity.setText("-- %");
        lblTemperature.setText("-- °C");
        moistureBar.setValue(0);
        humidityBar.setValue(0);
        temperatureBar.setValue(0);
        
        applyTheme(title, dataPanel, controlPanel); // Reapply theme on initialization
        SwingUtilities.updateComponentTreeUI(this);
    }
    
    public void pauseMonitoring() {
        if (timer != null && timer.isRunning()) {
            timer.stop(); 
            lblStatus.setText("System Status: PAUSED (Logs View)");
        }
    }

    private JPanel createDataPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(173, 216, 230), 2),
                "Live Sensor Readings", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), ThemeManager.getTitleColor()));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.WEST;
        JLabel moistureLabel = new JLabel("Soil Moisture:");
        moistureLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        panel.add(moistureLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0; 
        moistureBar = new JProgressBar(0, 100);
        moistureBar.setStringPainted(true);
        moistureBar.setForeground(new Color(100, 149, 237));
        panel.add(moistureBar, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        lblMoisture = new JLabel("-- %");
        lblMoisture.setFont(new Font("Monospaced", Font.BOLD, 16));
        panel.add(lblMoisture, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel humidityLabel = new JLabel("Air Humidity:");
        humidityLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        panel.add(humidityLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        humidityBar = new JProgressBar(0, 100);
        humidityBar.setStringPainted(true);
        humidityBar.setForeground(new Color(255, 140, 0));
        panel.add(humidityBar, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        lblHumidity = new JLabel("-- %");
        lblHumidity.setFont(new Font("Monospaced", Font.BOLD, 16));
        panel.add(lblHumidity, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel tempLabel = new JLabel("Temperature:");
        tempLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        panel.add(tempLabel, gbc);

        int minTemp = 10;
        int maxTemp = 40; 
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        temperatureBar = new JProgressBar(minTemp, maxTemp);
        temperatureBar.setStringPainted(true);
        temperatureBar.setForeground(new Color(220, 20, 60));
        panel.add(temperatureBar, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        lblTemperature = new JLabel("-- °C");
        lblTemperature.setFont(new Font("Monospaced", Font.BOLD, 16));
        panel.add(lblTemperature, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        lblStatus = new JLabel("System Status: STOPPED", SwingConstants.CENTER);
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblStatus.setBorder(new EmptyBorder(15, 0, 0, 0));
        lblStatus.setForeground(Color.RED); 
        panel.add(lblStatus, gbc);

        return panel;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0)); 
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        btnBack = new JButton("◀ BACK TO SENSORS");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        
        btnLogs = new JButton("📊 VIEW DATA LOGS");
        btnLogs.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogs.setForeground(Color.WHITE);
        btnLogs.setFocusPainted(false);

        btnStart = new JButton("▶ START MONITORING");
        btnStart.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);

        btnStop = new JButton("■ STOP SYSTEM");
        btnStop.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnStop.setForeground(Color.WHITE);
        btnStop.setFocusPainted(false);

        panel.add(btnBack); 
        panel.add(btnLogs);
        panel.add(btnStart);
        panel.add(btnStop);

        return panel;
    }
    
    private void connectDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/pechay_system", "root", "");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parentFrame, "Database connection failed: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupTimerAndActions() {
        timer = new Timer(5000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simulateSensorData();
            }
        });

        btnStart.addActionListener(e -> {
            lblStatus.setText("System Status: RUNNING");
            lblStatus.setForeground(new Color(0, 100, 0));
            timer.start();
        });

        btnStop.addActionListener(e -> {
            lblStatus.setText("System Status: STOPPED");
            lblStatus.setForeground(Color.RED);
            timer.stop();
            lblMoisture.setText("-- %");
            lblHumidity.setText("-- %");
            lblTemperature.setText("-- °C");
            moistureBar.setValue(0);
            humidityBar.setValue(0);
            temperatureBar.setValue(0);
        });
        
        btnBack.addActionListener(e -> {
            if (timer.isRunning()) {
                timer.stop();
            }
            parentFrame.showPanel(MainApplicationFrame.SENSOR_SELECT_PANEL);
        });

        btnLogs.addActionListener(e -> parentFrame.launchDataLogs(currentSensorID));
    }
    
    private void simulateSensorData() {
        Random rand = new Random();
        int moisture = rand.nextInt(101);
        int humidity = rand.nextInt(101);
        int temperature = rand.nextInt(21) + 20; 
        String status;
        Color statusColor;

        if (moisture < 40) {
            status = "WATERING ON (Dry)";
            statusColor = Color.BLUE;
        } else {
            status = "WATERING OFF (Optimal/Wet)";
            statusColor = new Color(0, 100, 0);
        }
        
        lblMoisture.setText(moisture + " %");
        lblHumidity.setText(humidity + " %");
        lblTemperature.setText(temperature + " °C");
        lblStatus.setText("System Status: " + status);
        lblStatus.setForeground(statusColor);

        moistureBar.setValue(moisture);
        moistureBar.setString(moisture + " %");
        humidityBar.setValue(humidity);
        humidityBar.setString(humidity + " %");
        temperatureBar.setValue(temperature);
        temperatureBar.setString(temperature + " °C");

        saveToDatabase(moisture, humidity, temperature, status); 
    }

    private void saveToDatabase(int moisture, int humidity, int temperature, String status) {
        try {
            if (conn != null && currentSensorID != null && !currentSensorID.equals("N/A")) {
                String sql = "INSERT INTO sensor_data (sensor_id, moisture, humidity, temperature, status) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                
                stmt.setString(1, currentSensorID); 
                stmt.setInt(2, moisture);
                stmt.setInt(3, humidity);
                stmt.setInt(4, temperature);
                stmt.setString(5, status);
                
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Database insert error: " + e.getMessage());
        }
    }
    
    /** Public method for applying theme, called by MainApplicationFrame.applyThemeToAll() */
    public void applyTheme(JLabel titleLabel, JPanel dataPanel, JPanel controlPanel) {
        Color bgColor = ThemeManager.getBackgroundColor();
        Color panelColor = ThemeManager.getPanelColor();
        Color textColor = ThemeManager.getTextColor();
        Color titleColor = ThemeManager.getTitleColor();
        
        setBackground(bgColor); 
        titleLabel.setForeground(titleColor);

        dataPanel.setBackground(panelColor);
        if (dataPanel.getBorder() instanceof TitledBorder) {
            TitledBorder border = (TitledBorder) dataPanel.getBorder();
            border.setTitleColor(titleColor);
            
            border.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme() == Theme.DARK ? 
                                                            new Color(90, 90, 100) : new Color(173, 216, 230), 2));
        }
        
        for (Component c : dataPanel.getComponents()) {
            if (c instanceof JLabel) {
                if (c != lblStatus) {
                    c.setForeground(textColor);
                }
            } else if (c instanceof JProgressBar) {
                c.setBackground(ThemeManager.getCurrentTheme() == Theme.DARK ? new Color(70, 70, 80) : new Color(230, 230, 250));
            }
        }
        
        controlPanel.setBackground(bgColor);
        for (Component c : controlPanel.getComponents()) {
             if (c instanceof JButton) {
                 JButton btn = (JButton) c;
                 if (btn == btnBack) {
                     btn.setBackground(new Color(70, 130, 180));
                 } else if (btn == btnLogs) {
                     btn.setBackground(new Color(255, 165, 0));
                 } else if (btn == btnStart) {
                     btn.setBackground(new Color(60, 179, 113));
                 } else if (btn == btnStop) {
                     btn.setBackground(new Color(255, 99, 71));
                 }
             }
        }
    }
}