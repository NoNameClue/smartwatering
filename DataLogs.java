package smartwatering;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.*;
import smartwatering.ThemeManager.Theme;

public class DataLogs extends JPanel { 

    private MainApplicationFrame parentFrame;
    private JLabel header;
    private JTable dataTable;
    private JScrollPane scrollPane;
    private JButton btnBack;
    private JPanel buttonWrapper; 
    
    private String sensorID;
    private DefaultTableModel tableModel;

    public DataLogs(MainApplicationFrame parent, String initialSensorID) {
        this.parentFrame = parent;
        this.sensorID = initialSensorID;
        
        initializeUI();
        applyTheme();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));

        header = new JLabel("Pechay Sensor History", SwingConstants.CENTER); 
        header.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(header, BorderLayout.NORTH);

        String[] columnNames = {"Timestamp", "Moisture (%)", "Humidity (%)", "Temperature (°C)", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 4) return String.class; 
                return Integer.class;
            }
        };
        
        dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("Monospaced", Font.PLAIN, 14));
        dataTable.setRowHeight(28); 
        dataTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); 
        
        scrollPane = new JScrollPane(dataTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(173, 216, 230), 2),
                "Database Records", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), ThemeManager.getTitleColor()));
        
        add(scrollPane, BorderLayout.CENTER);

        btnBack = new JButton("◀ Return to Dashboard");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setPreferredSize(new Dimension(250, 45));

        buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.add(btnBack);
        add(buttonWrapper, BorderLayout.SOUTH);

        btnBack.addActionListener(e -> {
            parentFrame.showPanel(MainApplicationFrame.DASHBOARD_PANEL);
        });
    }

    public void loadLogs(String newSensorID) {
        this.sensorID = newSensorID;
        header.setText("Pechay Sensor History for: " + sensorID);
        tableModel.setRowCount(0);

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/pechay_system", "root", "")) {

            String sql = "SELECT timestamp, moisture, humidity, temperature, status FROM sensor_data WHERE sensor_id = ? ORDER BY timestamp DESC";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, sensorID);
            
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getTimestamp("timestamp").toString(),
                    rs.getInt("moisture"),
                    rs.getInt("humidity"),
                    rs.getInt("temperature"),
                    rs.getString("status")
                });
            }
            
            initColumnSizes(dataTable);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parentFrame, "Failed to load data logs: " + e.getMessage(), 
                                          "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initColumnSizes(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        TableColumn column = null;
        Component comp = null;
        int headerWidth = 0;
        int cellWidth = 0;
        
        table.getTableHeader().setReorderingAllowed(false);
        
        for (int i = 0; i < model.getColumnCount(); i++) {
            column = table.getColumnModel().getColumn(i);
            headerWidth = 0;
            cellWidth = 0;
            
            comp = table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
                         table, column.getHeaderValue(), false, false, 0, i);
            headerWidth = comp.getPreferredSize().width;

            for (int row = 0; row < table.getRowCount(); row++) {
                comp = table.getDefaultRenderer(model.getColumnClass(i)).getTableCellRendererComponent(
                        table, model.getValueAt(row, i), false, false, row, i);
                cellWidth = Math.max(cellWidth, comp.getPreferredSize().width);
            }
            
            column.setPreferredWidth(Math.max(headerWidth, cellWidth) + 20);
        }
    }

    /** Applies the current application theme. */
    public void applyTheme() {
        Color bgColor = ThemeManager.getBackgroundColor();
        Color panelColor = ThemeManager.getPanelColor();
        Color textColor = ThemeManager.getTextColor();
        Color titleColor = ThemeManager.getTitleColor();

        setBackground(bgColor);
        header.setForeground(titleColor);

        if (scrollPane.getBorder() instanceof TitledBorder) {
            TitledBorder border = (TitledBorder) scrollPane.getBorder();
            border.setTitleColor(titleColor);
            
            border.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme() == Theme.DARK ? 
                                                            new Color(90, 90, 100) : new Color(173, 216, 230), 2));
        }

        dataTable.setBackground(panelColor);
        dataTable.setForeground(textColor);
        dataTable.getTableHeader().setBackground(titleColor);
        dataTable.getTableHeader().setForeground(Color.WHITE);
        scrollPane.getViewport().setBackground(panelColor);
        
        btnBack.setBackground(new Color(70, 130, 180));
        
        if (buttonWrapper != null) {
            buttonWrapper.setBackground(bgColor); 
        }
    }
}