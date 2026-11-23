
package com.team1.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;


import com.team1.api.ApiClient;
import com.team1.config.SettingConfig;
import com.team1.service.DroneService;
import com.team1.service.ReportExporter;
import com.team1.service.ReportService;
import com.team1.service.TextReportExporter;

import java.util.logging.Logger;

/** 
 * the GUI layout/Main Window of the Drone Simulation Interface application.
 *it  provides the navigation menu and displays the content of the selected page.
 * 
 *  @author Duc Thien Nguyen
 * @since 1.0
*/
public class MainFrame extends JFrame {
    private JPanel contentPanel;
    private JLabel titleLabel;
    private final SettingConfig config;

    private static final Logger LOGGER = Logger.getLogger(MainFrame.class.getName());

    /** Constructor initializes the main window, sets up the layout, and loads the application configuration.*/
    public MainFrame() {
        setTitle("Drone Simulation Interface");
        setSize(1000, 500); 
        setResizable(true );
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                LOGGER.info("Terminating Drone Simulation Interface ...");
                System.out.println("---------------- THE END ----------------");
            }
        });

        setLocationRelativeTo(null); 
        
        setLayout(new BorderLayout());
        add(createLHSbar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);
        
        LOGGER.info("MainFrame Started Successfully ");       
        
        config = SettingConfig.load(); 
        
        showPage("Dashboard");
         
    }

    /**
    * Creates the left-hand side control panel (LHSbar) with buttons for switching between different pages.
    * @return the JPanel representing the left-hand side control panel
    */
    private JPanel createLHSbar() {
        JPanel sidebar = new JPanel(new GridLayout(6, 1, 0, 10));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(15, 23, 42)); 
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel header = new JLabel("Control Panel", SwingConstants.CENTER);
        header.setForeground(Color.YELLOW);
        header.setFont(new Font("Times New Roman", Font.BOLD, 26));

        sidebar.add(header);
        sidebar.add(createButton("Dashboard", "/dashboardIcon.png")); 
        sidebar.add(createButton("Catalog", "/catalogIcon.png")); 
        sidebar.add(createButton("Dynamics", "/dynamicsIcon.png")); 
        sidebar.add(createButton("Reports", "/reportIcon.png"));
        sidebar.add(createButton("Settings", "/settingIcon.png")); 

        return sidebar;
    }

    
    /**
     * Creates the main area of the application where the content of the selected page is displayed.
     * @return the JPanel representing the main area of the application
    */
    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(248, 250, 252));
        main.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        titleLabel = new JLabel();
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 0, 0)); 
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
       
        main.add(titleLabel, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);

        return main;
    }    

    /**
     * Creates a button with the specified text and icon.
     * @param text the text for the button
     * @param iconPath the path to the icon image
     * @return the created JButton
     */
    private JButton createButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(37, 99, 235)); 
        button.setFont(new Font("Times New Roman", Font.BOLD, 16));
        button.setFocusPainted(false);   

        if (iconPath != null && !iconPath.isEmpty()) {
            ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
            Image scaledImage = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaledImage));
        }
      
        button.addActionListener(e -> showPage(text));
        return button;
    }


    /**
     * Switches between different pages based on the button clicked.
     * @param pageName the name of the page to display
     */
    private void showPage(String pageName) {
        titleLabel.setText(pageName);
        contentPanel.removeAll();
        System.out.println("------------------------------------------------------------");
        LOGGER.info("Switching to page: " + pageName);

        switch (pageName) {
            case "Dashboard" -> contentPanel.add(new DashboardPanel(config),BorderLayout.CENTER);
            case "Catalog" -> contentPanel.add( new CatalogPanel(config), BorderLayout.CENTER);
            case "Dynamics" -> contentPanel.add( new DynamicsPanel(config), BorderLayout.CENTER);
            case "Reports" ->  contentPanel.add( new ReportPanel(createReportService(), createReportExporter()), BorderLayout.CENTER);
            case "Settings" -> contentPanel.add( new SettingPanel(config), BorderLayout.CENTER);
            default ->  LOGGER.warning("Unknown page requested: " + pageName);

        }
        contentPanel.revalidate(); 
        contentPanel.repaint();
    }

    /**
     * Creates the report service used by the report panel.
     * 
     * @return the configured report service
    */
    private ReportService createReportService() {
        ApiClient client = new ApiClient(config);
        DroneService droneService = new DroneService(client);
        ReportService reportService = new ReportService(droneService);

        return reportService;
    }
    
    /**
     * Creates the exporter used to save generated reports.
     * 
     * @return the report exporter
    */
    private ReportExporter createReportExporter(){
        return new TextReportExporter();
    }
}
