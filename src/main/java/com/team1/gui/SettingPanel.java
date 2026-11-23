
package com.team1.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.net.URI;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

import com.team1.config.SettingConfig;
import com.team1.service.ConnectionTester;

/**
 * The settings panel allows users to configure the API connection settings manually, including the server URL and security token.
 * The panel provides functionality to save the settings and test the connection to the Drone API.
 * 
 * @author Duc Thien Nguyen
 * @since 2.0
 */
public class SettingPanel extends JPanel {
    private final SettingConfig config;
    private final ConnectionTester tester;

    private JTextField urlField;
    private JPasswordField tokenField;
    private JButton saveButton;
    private JButton testButton;
    private JProgressBar progressBar;
    private JLabel statusLabel;

    /**
     * Constructor initializes the settings panel with the provided configuration and sets up the UI components and their actions.
     * @param config the SettingConfig object containing the current configuration settings
    */
    public SettingPanel(SettingConfig config) {

        this.config = config;
        this.tester = new ConnectionTester();

        createComponents();
        createLayout();
        configureActions();
    }

    /** creates the UI components for the settings panel.*/
    private void createComponents() {
        urlField = new JTextField(config.getBaseUrl());
        tokenField = new JPasswordField(config.getToken());

        saveButton = new JButton("Save Settings");
        testButton = new JButton("Test Connection");

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        statusLabel = new JLabel("Enter the URL and token.");
        statusLabel.setForeground(new Color(75, 85, 99));
    }

    /**
     * Creates the layout of the settings panel
     * Layout is organized using both BorderLayout and GridBagLayout to arrange the components in a user-friendly manner.    
     */
    private void createLayout() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(224, 236, 255));
        setBorder( BorderFactory.createEmptyBorder(25,30,25,30));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    /**
     * Creates the header panel for the settings panel, including a title and a description.
     * @return the header of the settings panel
    */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel,BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel titleLabel =new JLabel("API Connection Settings");
        titleLabel.setFont(new Font("Times New Roman",Font.BOLD,24));

        JLabel descriptionLabel = new JLabel("Configure the Drone API server and authentication token.");
        descriptionLabel.setFont(new Font("Times New Roman",Font.PLAIN,14));

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(descriptionLabel);

        return headerPanel;
    }

    /**
     * Creates the main panel of the settings panel, including input fields for the server URL and security token, as well as buttons for saving settings and testing the connection.
     * @return the main panel of the settings panel
    */
    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setOpaque(true);
        mainPanel.setBackground(new Color(245,245,220));

        mainPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255,215,0), 4),
                        BorderFactory.createEmptyBorder(20,20,20,20)
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Server URL label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;

        mainPanel.add(new JLabel("Server URL:"),gbc);

        // Server URL field
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;

        mainPanel.add(urlField, gbc);

        // Security token label
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;

        mainPanel.add(new JLabel("Security Token:"),gbc);

        // Security token field
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1;

        mainPanel.add(tokenField, gbc);

        // Show token checkbox
        JCheckBox showTokenCheckBox = new JCheckBox("Show token");
        showTokenCheckBox.setOpaque(false);
        // Store the default echo character (for example: • or *).so it can be restored when the token is hidden again.
        char hiddenCharacter = tokenField.getEchoChar();

        showTokenCheckBox.addActionListener(event -> {
            if (showTokenCheckBox.isSelected()) {
                tokenField.setEchoChar((char) 0);  // If the checkbox is selected, show the real token by disabling the echo character.
            } else {
                tokenField.setEchoChar(hiddenCharacter); // otherwise, hide the token by restoring the original echo character.
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(showTokenCheckBox, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveButton);
        buttonPanel.add(testButton);

        gbc.gridx = 1;
        gbc.gridy = 3;

        mainPanel.add(buttonPanel, gbc);

        // Loading bar
        gbc.gridx = 1;
        gbc.gridy = 4;

        mainPanel.add(progressBar, gbc);

        // Status text
        gbc.gridx = 1;
        gbc.gridy = 5;

        mainPanel.add(statusLabel, gbc);

        return mainPanel;
    }

    /**
     * Configures the actions for the buttons, including saving settings and testing the connection to the Drone API.
     */

    private void configureActions() {
        saveButton.addActionListener(event -> saveSettings());

        testButton.addActionListener(event -> {
            String url = urlField.getText().trim();
            String token = new String(tokenField.getPassword()).trim();

            if (!inputIsValid(url, token)) {
                return;
            }

            tester.test(
                url,
                token,
                new ConnectionTester.ConnectionListener() {
                        @Override public void onTesting() { showTestingStatus();}
                        @Override public void onSuccess(String response) { showConnectionSuccess();}
                        @Override public void onFailure(String message) {showConnectionFailure(message);}
                    }
            );
        });
    }

    /**Saves the configuration settings entered by the user to the config file.*/
    private void saveSettings() {
        String url = urlField.getText().trim();
        String token = new String( tokenField.getPassword()).trim();

        if (!inputIsValid(url, token)) {
            return;
        }

        config.setBaseUrl(url);
        config.setToken(token);

        try {
            config.save();
            showSuccessStatus("Settings saved successfully.");            

            JOptionPane.showMessageDialog(
                    this,
                    "The API settings were saved successfully.",
                    "Settings Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException exception) {
            showError("The settings could not be saved: "+ exception.getMessage());
        }
    }

    /**
     * Validates the input fields for the server URL and security token.
     *
     * @param url   the server URL to validate
     * @param token the security token to validate
     * @return true if the input is valid, false otherwise
     */
    private boolean inputIsValid( String url,String token) {
        if (url.isEmpty()) {
            showError("Server URL must not be empty.");
            return false;
        }

        if (token.isEmpty()) {
            showError("Security token must not be empty.");
            return false;
        }

        try {
            URI uri = URI.create(url);
            String protocol = uri.getScheme();

            if (uri.getHost() == null) {
                showError( "Enter a valid server URL." );
                return false;
            }

            if (!"http".equalsIgnoreCase(protocol)&& !"https".equalsIgnoreCase(protocol)) {
                showError( "The server URL must use HTTP or HTTPS." );
                return false;
            }

        } catch (IllegalArgumentException exception) {
            showError("Enter a valid server URL.");
            return false;
        }

        return true;
    }

    /** Displays the testing status message and updates the UI to indicate that the API connection is being tested. */
    private void showTestingStatus() {
        setLoading(true);
        statusLabel.setForeground(new Color(75, 85, 99));
        statusLabel.setText("Testing API connection...");
    }

    /** Displays a success message when the API connection is successful.*/
    private void showConnectionSuccess() {
        setLoading(false);
        showSuccessStatus("Connection successful.");
        JOptionPane.showMessageDialog(
                this,
                "Connection successful.\nThe Drone API is available.",
                "Connection Test",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Displays a failure message when the API connection fails.
     * @param message the failure message to display
     */
    private void showConnectionFailure(String message) {
        setLoading(false);
        statusLabel.setForeground(new Color(190, 30, 45));
        statusLabel.setText("Connection failed.");

        if (message == null || message.isBlank()) {
            message = "Could not connect to the Drone API.";
        }
        showError(message);
    }

    /**
     * Sets the loading state of the settings panel, enabling or disabling the input fields and buttons based on whether a connection test is in progress.
     * @param loading true to indicate that a connection test is in progress, false otherwise
    */
    private void setLoading(boolean loading) {
        progressBar.setVisible(loading);
        saveButton.setEnabled(!loading);
        testButton.setEnabled(!loading);
        urlField.setEnabled(!loading);
        tokenField.setEnabled(!loading);
    }

    /**
     * Displays a success status message in the settings panel.
     * @param message the success message to display
     */
    private void showSuccessStatus(String message) {
        statusLabel.setForeground(new Color(22, 120, 70));
        statusLabel.setText(message);
    }


    /**
     * Displays an error message in the settings panel.
     * @param message the error message to display
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Configuration Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
