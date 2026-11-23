package com.team1.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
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
import com.team1.model.DroneType;
import com.team1.service.DroneService;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Displays a paginated table of drone types retrieved from the API. 
 * 
 * @author Duc Thien Nguyen
*/
public class CatalogPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(CatalogPanel.class.getName());
    private static final int PAGE_SIZE = 10;

    private final SettingConfig config;
    private final DefaultTableModel tableModel;
    private final JTable catalogTable;
    private final JButton previousButton;
    private final JButton nextButton;
    private final JButton refreshButton;
    private final JLabel pageLabel;
    private final JLabel statusLabel;

    private int currentOffset;
    private int totalItems;

    /**
     * Initializes the CatalogPanel with the provided configuration.
     * 
     * @param config the application configuration containing API settings
    */
    public CatalogPanel(SettingConfig config) {
        this.config = config;

        currentOffset = 0;
        totalItems = 0;
        
        setBackground(new Color(224, 236, 255));

        tableModel = createTableModel();
        catalogTable = createTable();
        

        previousButton = new JButton("Previous");
        nextButton = new JButton("Next");
        refreshButton = new JButton("Refresh Page");
        refreshButton.setForeground(Color.WHITE );
        refreshButton.setBackground(new Color(37, 99, 235));
        refreshButton.setFont(new Font("Times New Roman", Font.BOLD, 16)); 
        refreshButton.setFocusPainted(false); 
        

        pageLabel = new JLabel("Page 1 / 1");
        statusLabel = new JLabel("Ready.");

        configurePanel();
        configureActions();
        loadCurrentPage();
    }
    
    /** Configures the layout and components of the CatalogPanel. */
    private void configurePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(new JScrollPane(catalogTable),BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    /**
     * Creates the non-editable table model for drone data.
     * @return the default table model
     */
    private DefaultTableModel createTableModel() {
        String[] columns = {"ID","Manufacturer","Type","Weight","Max Speed","Battery Capacity","Control Range","Max Carriage"};

        return new DefaultTableModel(columns, 0) {
            @Override 
            public boolean isCellEditable(int row,int column) {
                return false;
            }
        };
    }

    /**
     * Creates the table for displaying drone data.
     * @return the configured catalog table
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
     * @return the header panel
    */
    private JPanel createHeaderPanel() {
        JLabel title = new JLabel("Drone Model ");
        title.setFont(new Font("Times New Roman",Font.BOLD,24));

        JLabel description = new JLabel("Static properties of all available drone models.");
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.add(title);
        textPanel.add(description);
        textPanel.setOpaque(false);

        JPanel header = new JPanel( new BorderLayout());
        header.add(textPanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);
        header.setOpaque(false);

        return header;
    }

    /**
     * Creates the bottom panel containing the pagination controls and status label.
     * @return the bottom panel
     */ 
    private JPanel createBottomPanel() {
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        paginationPanel.add(previousButton);
        paginationPanel.add(pageLabel);
        paginationPanel.add(nextButton);
        paginationPanel.setOpaque(false);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statusLabel,BorderLayout.WEST);
        bottomPanel.add(paginationPanel, BorderLayout.EAST );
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

    /** Loads the current page of drone types from the API.*/
    private void loadCurrentPage() {
        if (!config.isConfigured()) { 
                LOGGER.warning("\"Cannot load drone catalog: API configuration is missing.");
                statusLabel.setText("API configuration is missing.");
                JOptionPane.showMessageDialog(
                    this,
                    "Please open Settings and enter the API URL and security token first.",
                    "Missing Configuration !",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        LOGGER.info("Loading drone catalog at offset " + currentOffset+ " ... ");
        setLoading(true);


        SwingWorker<Pagination<DroneType>, Void> worker =
                new SwingWorker<>() {

                    @Override 
                    protected Pagination<DroneType> doInBackground() throws ApiException, IOException {
                        ApiClient client = new ApiClient(config);
                        DroneService service = new DroneService(client);
                        return service.getDroneTypes( PAGE_SIZE,currentOffset);
                    }

                    @Override 
                    protected void done() {
                        try {
                            Pagination<DroneType> page = get();

                            totalItems = page.getCount();

                            updateTable(page.getResults());
                            updatePagination();

                            LOGGER.info( "Drone catalog loaded successfully. Records: " + page.getResults().size() );


                            statusLabel.setText( "Loaded " + page.getResults().size() + " of " + totalItems + " drone models.");

                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            showError("Loading was interrupted.", e);

                        } catch (ExecutionException e) {
                            Throwable cause = e.getCause();

                            String message;
                            if (cause instanceof ApiException) {
                                message = cause.getMessage();
                            } else {
                                message = "Could not load drone models.";
                            }

                            showError(message, e);

                        } finally {
                            setLoading(false);
                        }
                    }
                };

        worker.execute();
    }

    /**
     * Updates the table with the provided list of drone types.
     * @param droneTypes the list of drone types to display in the table
    */
    private void updateTable(List<DroneType> droneTypes) {
        tableModel.setRowCount(0);

        for (DroneType droneType : droneTypes) {
            tableModel.addRow(new Object[]{
                    droneType.getId(),
                    droneType.getManufacturer(),
                    droneType.getTypename(),
                    droneType.getWeight(),
                    droneType.getMaxSpeed(),
                    droneType.getBatteryCapacity(),
                    droneType.getControlRange(),
                    droneType.getMaxCarriage()
            });
        }
    }

    /**Updates the pagination controls based on the current offset and total items.*/
    private void updatePagination() {
        int currentPage = currentOffset / PAGE_SIZE + 1;

        int totalPages = Math.max(1, (int) Math.ceil( (double) totalItems / PAGE_SIZE));

        pageLabel.setText("Page " + currentPage + " / " + totalPages);
        previousButton.setEnabled(currentOffset > 0);
        nextButton.setEnabled(currentOffset + PAGE_SIZE < totalItems);
    }

    /**
     * Sets the loading state of the catalog panel.
     * @param loading true if the panel is loading data, false otherwise
     */
    private void setLoading(boolean loading) {
        refreshButton.setEnabled(!loading);

        if (loading) {
            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
            statusLabel.setText("Loading drone models...");
        } else {
            updatePagination();
        }
    }

    /**
     * Displays an error message in the status label and shows a dialog with the error details.
     * @param message the error message to display
     * @param exception the exception that caused the error
     */
    private void showError(String message,Exception exception) {
        LOGGER.log(Level.SEVERE, "Could not load Drone Catalog: " + message, exception);

        statusLabel.setText("Could not load drone models.");

        JOptionPane.showMessageDialog(
                this,
                message,
                "Catalog Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}