package com.team1.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import com.team1.api.ApiClient;
import com.team1.api.ApiException;
import com.team1.api.Pagination;
import com.team1.config.SettingConfig;
import com.team1.model.Drone;
import com.team1.model.DroneDynamics;
import com.team1.service.DroneService;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Displays the real-time movement and status of drone flights in a paginated table format.
 
 * @author Duc Thien Nguyen
 */
public class DynamicsPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(DynamicsPanel.class.getName());
    private static final int PAGE_SIZE = 20;

    private static final DateTimeFormatter DATE_FORMAT =DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SettingConfig config;

    private final DefaultTableModel tableModel;
    private final JTable dynamicsTable;

    private final JButton previousButton;
    private final JButton nextButton;
    private final JButton refreshButton;

    private final JLabel pageLabel;
    private final JLabel statusLabel;

    private int currentOffset;
    private int totalItems;

    /**
     * Constructs a DynamicsPanel with the specified SettingConfig.
     * @param config the SettingConfig object containing the base URL and token
    */

    public DynamicsPanel(SettingConfig config) {
        this.config = config;

        currentOffset = 0;
        totalItems = 0;

        setBackground(new Color(224, 236, 255));

        tableModel = createTableModel();
        dynamicsTable = createTable();

        previousButton = new JButton("Previous");
        nextButton = new JButton("Next");
        refreshButton = new JButton("Refresh Page");

        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(37, 99, 235));
        refreshButton.setFont(new Font("Times New Roman", Font.BOLD, 16));
        refreshButton.setFocusPainted(false);

        pageLabel = new JLabel("Page 1 / 1");
        statusLabel = new JLabel("Ready.");

        configurePanel();
        configureActions();

        loadCurrentPage();
    }

    /**Configures the layout and components of the DynamicsPanel.*/
    private void configurePanel() {
        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(new JScrollPane(dynamicsTable), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    /**
     * Creates the table model for the dynamics table with predefined columns.
     * @return the DefaultTableModel for the dynamics table
    */
    private DefaultTableModel createTableModel() {
        String[] columns = { "Drone ID", "Serial Number", "Speed", "Battery", "Status", "Latitude", "Longitude", "Last Seen" };
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * Creates the dynamics table with the specified table model and configurations.
     * @return the JTable representing the dynamics table
    */
    private JTable createTable() {
        JTable table = new JTable(tableModel);

        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);

        return table;
    }

    /**
     * Creates the header panel containing the title, description, and refresh button.
     * @return the JPanel representing the header panel
    */
    private JPanel createHeaderPanel() {
        JLabel titleLabel = new JLabel("Drone Dynamics");
        titleLabel.setFont(new Font("Times New Roman",Font.BOLD,24));

        JLabel descriptionLabel = new JLabel("The realtime movement and status of the drone flights.");
        JPanel textPanel = new JPanel(new GridLayout(2, 1));

        textPanel.add(titleLabel);
        textPanel.add(descriptionLabel);
        textPanel.setOpaque(false);

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.add(textPanel,BorderLayout.WEST);
        headerPanel.add(refreshButton,BorderLayout.EAST);
        headerPanel.setOpaque(false);

        return headerPanel;
    }

    /**
     * Creates the bottom panel containing the status label and pagination controls.
     * @return the JPanel representing the bottom panel
    */
    private JPanel createBottomPanel() {
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        paginationPanel.add(previousButton);
        paginationPanel.add(pageLabel);
        paginationPanel.add(nextButton);
        paginationPanel.setOpaque(false);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statusLabel,BorderLayout.WEST);
        bottomPanel.add(paginationPanel,BorderLayout.EAST);
        bottomPanel.setOpaque(false);

        return bottomPanel;
    }

    /**Configures the actions for the pagination and refresh buttons.*/
    private void configureActions() {
        previousButton.addActionListener(event -> {
            if (currentOffset >= PAGE_SIZE) {
                currentOffset -= PAGE_SIZE;
                loadCurrentPage();
            }
        });

        nextButton.addActionListener(event -> {
            if (currentOffset + PAGE_SIZE < totalItems) {
                currentOffset += PAGE_SIZE;
                loadCurrentPage();
            }
        });

        refreshButton.addActionListener(event -> loadCurrentPage());
    }

    /** Loads the current page of drone dynamics from the API.*/
    private void loadCurrentPage() {
        LOGGER.info("Loading drone dynamics at offset " + currentOffset + "...");

        if (!config.isConfigured()) {
            LOGGER.warning("\"Cannot load drone catalog: API configuration is missing.");
            
            statusLabel.setText("API configuration is missing.");

            JOptionPane.showMessageDialog(
                    this,
                    "Please open Settings and enter the API URL and security token first.",
                    "Missing Configuration",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        setLoading(true);

        SwingWorker<Pagination<DroneDynamics>, Void> worker = new SwingWorker<>() {

                    @Override protected Pagination<DroneDynamics> doInBackground() throws ApiException, IOException {
                        ApiClient client = new ApiClient(config);
                        DroneService service = new DroneService(client);
                        return service.getDroneDynamicsPage(PAGE_SIZE,currentOffset );
                    }

                    @Override protected void done() {
                        try {
                            Pagination<DroneDynamics> page = get();
                            totalItems = page.getCount();
                            updateTable(page.getResults());
                            updatePagination();
                            
                            LOGGER.info( "Drone dynamics loaded successfully. Records: " + page.getResults().size() + ", total: " + totalItems);
                            
                            statusLabel.setText("Loaded " + page.getResults().size() + " of " + totalItems + " dynamics records.");

                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            showError( "Loading was interrupted.", exception );

                        } catch (ExecutionException exception) {
                            Throwable cause = exception.getCause();
                            String message;

                            if (cause instanceof ApiException) {
                                message = cause.getMessage();
                            } else if (cause instanceof IOException) {
                                message = "Could not read dynamics data.";
                            } else {
                                message = "Could not load drone dynamics.";
                            }
                            showError(message, exception );

                        } finally {
                            setLoading(false);
                        }
                    }
                };

        worker.execute();
    }

    /**
     * Updates the dynamics table with the provided list of drone dynamics.
     * @param dynamicsList the list of drone dynamics to display
     */
    private void updateTable(List<DroneDynamics> dynamicsList) {
        tableModel.setRowCount(0);

        if (dynamicsList == null) {
            return;
        }

        for (DroneDynamics dynamics : dynamicsList) {
            Drone drone = dynamics.getDroneOBJ();

            Object droneId;
            String serialNumber;

            if (drone == null) {
                droneId = "N/A";
                serialNumber = "N/A";
            } else {
                droneId = drone.getId();
                serialNumber = drone.getSerialNumber();
            }

            tableModel.addRow(
                    new Object[] {
                            droneId,
                            serialNumber,
                            dynamics.getSpeed(),
                            dynamics.getBatteryStatus(),
                            dynamics.getStatus(),
                            dynamics.getLatitude(),
                            dynamics.getLongitude(),
                            formatDateTime(dynamics.getLastSeen())
                    }
            );
        }
    }

    /**
     * Formats the provided OffsetDateTime into a string representation.
     * @param dateTime the OffsetDateTime to format
    */
    private String formatDateTime(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return "N/A";
        }

        return dateTime.format(DATE_FORMAT);
    }

    /**Updates the pagination controls based on the current offset and total items.*/
    private void updatePagination() {
        int currentPage = currentOffset / PAGE_SIZE + 1;
        int totalPages = Math.max( 1, (int) Math.ceil( (double) totalItems / PAGE_SIZE ) );

        pageLabel.setText( "Page " + currentPage + " / " + totalPages );

        previousButton.setEnabled( currentOffset > 0 );
        nextButton.setEnabled(currentOffset + PAGE_SIZE < totalItems );
    }

    /**
     * Sets the loading state of the panel, enabling or disabling buttons and updating the status label.
     * @param loading true to indicate loading is in progress, false otherwise
    */
    private void setLoading(boolean loading) {
        refreshButton.setEnabled(!loading);

        if (loading) {
            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
            statusLabel.setText( "Loading drone dynamics..." );
        } else {
            updatePagination();
        }
    }

    /**
     * Displays an error message to the user.
     * @param message the error message to display
     * @param exception the exception that caused the error
     */
    private void showError( String message, Exception exception ) {
        LOGGER.log( Level.SEVERE, "Could not load drone dynamics: " + message, exception);

        statusLabel.setText("Could not load drone dynamics.");

        JOptionPane.showMessageDialog(
                this,
                message,
                "Dynamics Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}