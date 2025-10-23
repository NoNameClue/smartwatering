package smartwatering;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import smartwatering.ThemeManager.Theme;

public class Settings extends JPanel {

    private MainApplicationFrame parentFrame;
    private JLabel header;
    private JComboBox<String> themeComboBox;
    private JButton btnSave, btnBack;

    public Settings(MainApplicationFrame parent) {
        this.parentFrame = parent;
        
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(40, 40, 40, 40));

        initializeUI();
        applyTheme();
    }

    private void initializeUI() {
        // --- Header (NORTH) ---
        header = new JLabel("Application Settings", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(header, BorderLayout.NORTH);

        // --- Settings Form (CENTER) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Theme Label
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        JLabel themeLabel = new JLabel("Select Application Theme:");
        themeLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        formPanel.add(themeLabel, gbc);

        // Theme Dropdown
        String[] themes = {"Light Mode", "Dark Mode"};
        themeComboBox = new JComboBox<>(themes);
        
        themeComboBox.setSelectedItem(ThemeManager.getCurrentTheme() == Theme.LIGHT ? "Light Mode" : "Dark Mode");
        themeComboBox.setEnabled(true); 

        gbc.gridx = 1; gbc.weightx = 1.0;
        themeComboBox.setFont(new Font("SansSerif", Font.PLAIN, 16));
        formPanel.add(themeComboBox, gbc);
        
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(173, 216, 230), 2),
                "Visuals", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), ThemeManager.getTitleColor()));

        add(formPanel, BorderLayout.CENTER);

        // --- Buttons (SOUTH) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        
        btnBack = new JButton("◀ Discard and Back");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBack.setForeground(Color.WHITE);
        btnBack.setBackground(new Color(105, 105, 105));
        btnBack.addActionListener(e -> parentFrame.showPanel(MainApplicationFrame.HOME_PANEL));

        btnSave = new JButton("💾 Save and Apply Theme");
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(new Color(70, 130, 180));
        btnSave.setEnabled(true);
        btnSave.addActionListener(e -> saveSettings());

        buttonPanel.add(btnBack);
        buttonPanel.add(btnSave);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void saveSettings() {
        String selected = (String) themeComboBox.getSelectedItem();
        Theme newTheme = selected.equals("Dark Mode") ? Theme.DARK : Theme.LIGHT;

        ThemeManager.setTheme(newTheme);
        
        parentFrame.applyThemeToAll(); 
        
    }
    
    /** Applies the current application theme. */
    public void applyTheme() {
        Color bgColor = ThemeManager.getBackgroundColor();
        Color panelColor = ThemeManager.getPanelColor();
        Color titleColor = ThemeManager.getTitleColor();
        Color textColor = ThemeManager.getTextColor();

        setBackground(bgColor);
        header.setForeground(titleColor);

        // Apply theme to the form panel
        Component centerComponent = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (centerComponent instanceof JPanel) {
            JPanel formPanel = (JPanel) centerComponent;
            formPanel.setBackground(panelColor);
            
            if (formPanel.getBorder() instanceof TitledBorder) {
                TitledBorder border = (TitledBorder) formPanel.getBorder();
                border.setTitleColor(titleColor);
                border.setBorder(BorderFactory.createLineBorder(ThemeManager.getCurrentTheme() == Theme.DARK ? 
                                                                new Color(90, 90, 100) : new Color(173, 216, 230), 2));
            }
            
            // Set text color for internal labels
            for (Component c : formPanel.getComponents()) {
                if (c instanceof JLabel) {
                    c.setForeground(textColor);
                }
            }
        }
        
        themeComboBox.setBackground(panelColor);
        themeComboBox.setForeground(textColor);

        // Button Panel background
        Component southComponent = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.SOUTH);
        if (southComponent instanceof JPanel) {
            southComponent.setBackground(bgColor);
        }
    }
}