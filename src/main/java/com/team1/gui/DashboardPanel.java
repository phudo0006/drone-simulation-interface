
package com.team1.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;

import com.team1.api.ApiClient;
import com.team1.api.ApiException;
import com.team1.api.Pagination;
import com.team1.config.SettingConfig;
import com.team1.model.Drone;
import com.team1.model.DroneDynamics;
import com.team1.model.DroneStatus;
import com.team1.service.DashboardMetrics;
import com.team1.service.DroneDataManager;
import com.team1.service.DroneService;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Displays drone statistics, search and filtering controls, and drone dynamics information on the dashboard.
 * @author Duc Thien Nguyen, Hoang Dinh Bach Nguyen
*/

public class DashboardPanel extends JPanel {
    private final SettingConfig config;
    private final DashboardMetrics metrics;

    private static final Logger LOGGER = Logger.getLogger(DashboardPanel.class.getName());
    private static final int PAGE_SIZE = 30;
    private List<Drone> dronesList = new ArrayList<>();
    private List<DroneDynamics> LatestDynamicsList = new ArrayList<>();

    private String currentSearchString = "";

    private final JLabel totalDronesValue;
    private final JLabel activeDronesValue;
    private final JLabel lowBatteryValue;
    private final JLabel averageSpeedValue;

    private final DefaultTableModel tableModel;
    private final JTextField searchField;
    private final JComboBox<String> statusFilter;       

    /**
     * Creates the dashboard panel and initializes its components.
     * 
     * @param config the application configuration
    */
    public DashboardPanel(SettingConfig config) {
        this.config = config;
        this.metrics = new DashboardMetrics();

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        totalDronesValue = new JLabel("0");
        activeDronesValue = new JLabel("0");
        lowBatteryValue = new JLabel("0");
        averageSpeedValue = new JLabel("0");
        searchField = new JTextField(20);

        String[] filterOptions = {"All","Active","Inactive","Low Battery"};
        statusFilter = new JComboBox<>(filterOptions);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(createStatisticsArea(),BorderLayout.NORTH);
        topPanel.add(createSearchFilterArea(),BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID","Serial Number","Status","Battery","Speed"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row,int column) {
                return false;
            }
        };

        JTable droneTable = new JTable(tableModel);
        droneTable.setRowHeight(24);
        droneTable.getTableHeader().setFont(new Font("Times New Roman",Font.BOLD,14));

        HighlighRenderer highlightRenderer = new HighlighRenderer();

        for (int column = 0; column < tableModel.getColumnCount(); column++) {
            droneTable.getColumnModel().getColumn(column).setCellRenderer(highlightRenderer);
        }

        add(new JScrollPane(droneTable),BorderLayout.CENTER);
    }

    /**
     * Creates the area containing the dashboard statistic cards and refresh button. 
     * @return the panel containing the dashboard statistics
    */
    private JPanel createStatisticsArea() {
        JPanel cards = new JPanel(new GridLayout(1, 5, 10, 10));
        cards.setBackground(Color.WHITE);

        cards.add(createCard("Total Drones",totalDronesValue));
        cards.add(createCard("Active",activeDronesValue));
        cards.add(createCard("Low Battery",lowBatteryValue));
        cards.add(createCard("Average Speed",averageSpeedValue));
        cards.add(createRefreshButton());
        return cards;
    }

    /**
     * Creates the search and filter controls for the dashboard.
     * 
     * @return the panel containing the search and filter controls
    */
    private JPanel createSearchFilterArea() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        panel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search:");
        JLabel filterLabel = new JLabel("Filter:");

        JButton searchButton = new JButton("Search");
        JButton filterButton = new JButton("Apply Filter");


        //search action listener
        searchButton.addActionListener(event -> {
            currentSearchString = searchField.getText().trim().toLowerCase();
            LOGGER.info("Search keyword: " + currentSearchString);

            searchDrones();
        });


        //filter action listener
        filterButton.addActionListener(event -> {
            String selectedFilter = (String) statusFilter.getSelectedItem();
            
            LOGGER.info("Applying dashboard filter: " + selectedFilter);
            List<DroneDynamics> filtered = filterDynamics(LatestDynamicsList, selectedFilter);

            updateTable(dronesList, filtered);

            LOGGER.info( "Filter applied successfully. Results: " + filtered.size() );

        });

        panel.add(searchLabel);
        panel.add(searchField);
        panel.add(searchButton);

        panel.add(filterLabel);
        panel.add(statusFilter);
        panel.add(filterButton);

        return panel;
    }

    /**
     * Creates a card for displaying a dashboard statistic.
     * 
     * @param title the title displayed on the card
     * @param valueLabel the label displaying the statistic value
     * @return the created statistic card
    */
    private JPanel createCard(String title,JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(new Color(56, 175, 136));
        card.setBorder(BorderFactory.createLineBorder(Color.YELLOW,3));

        JLabel cardTitle = new JLabel(title,SwingConstants.CENTER);
        cardTitle.setFont(new Font("Times New Roman",Font.BOLD,15));
        cardTitle.setForeground(Color.YELLOW);

        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setFont(new Font("Times New Roman", Font.BOLD, 26));
        valueLabel.setForeground(Color.BLUE);

        if ("Low Battery".equals(title)) {
            cardTitle.setForeground(Color.RED);
            valueLabel.setForeground(Color.RED);
        }

        card.add(cardTitle);
        card.add(valueLabel);

        return card;
    }

    /**
     * Creates the button used to refresh the dashboard data.
     * 
     * @return the configured refresh button
    */
    private JButton createRefreshButton() {
        JButton refreshButton = new JButton("Refresh Page");

        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBackground( new Color(37, 99, 235));
        refreshButton.setFont(new Font("Times New Roman",Font.BOLD,16));
        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(event -> refreshDashboard());
        return refreshButton;
    }


    //------Everything here is to calculate metrics and update dashboard table after clicking the refresh button----------
    
    /** Loads the latest drone data from the API and refreshes the dashboard in the background. */
    private void refreshDashboard() {

        LOGGER.info("Refreshing dashboard ...");

        if (!config.isConfigured()) {
            LOGGER.warning( "Cannot refresh dashboard: API configuration is missing.");


            JOptionPane.showMessageDialog(
                    this,
                    "Please open Settings and enter the API URL and security token first.",
                    "Missing Configuration",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SwingWorker<DashboardData, Void> worker = new SwingWorker<>() {
            
            @Override
            protected DashboardData doInBackground() throws ApiException, IOException {
                ApiClient client = new ApiClient(config);
                DroneService service = new DroneService(client);

                //-----------this is for getting latest dynamics page-----------------
                Pagination<Drone> dronePage = service.getDrones(PAGE_SIZE, 0);
                Pagination<DroneDynamics> dynamicsPage = service.getLatestDynamicsPage();

                return new DashboardData(
                    dronePage.getResults(),
                    dynamicsPage.getResults()
                );
                
                /*-----------this is for getting latest dynamics for each drone-----------------
                DroneDataManager dataManager = new DroneDataManager();

                Pagination<Drone> dronePage = service.getDrones(PAGE_SIZE, 0);

                List<DroneDynamics> allDynamics = service.getAllDroneDynamics();

                List<DroneDynamics> latestDynamics = dataManager.getLatestDynamicsForEachDrone(allDynamics);

                return new DashboardData(
                    dronePage.getResults(),
                    latestDynamics
                );
                */

            }

            @Override
            protected void done() {
                try {
                    DashboardData data = get();

                    dronesList = data.getDrones();
                    LatestDynamicsList = data.getDynamics();

                    updateMetrics(dronesList, LatestDynamicsList);
                    updateTable(dronesList, LatestDynamicsList);
                    LOGGER.info( "Dashboard loaded successfully. Drones: " + dronesList.size() + ", dynamics: " + LatestDynamicsList.size());

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showError("Dashboard loading was interrupted.", e);

                } catch (ExecutionException e) {                                    
                    Throwable cause = e.getCause();

                    String message;

                    if (cause instanceof ApiException) {
                        message = cause.getMessage();
                    } else if (cause instanceof IOException) {
                        message = "Could not communicate with the API.";
                    } else {
                        message = "Could not load dashboard data.";
                    }

                    showError(message, e);
                }
            }
        };

        worker.execute();

    }

    /** Loads the latest drone data from the API and refreshes the dashboard in the background. */
    private static class DashboardData {

        private final List<Drone> drones;
        private final List<DroneDynamics> dynamics;

        /**
         * Creates a container for the loaded dashboard data.
         * 
         * @param drones the loaded drones
         * @param dynamics the loaded drone dynamics
        */
        public DashboardData(
                List<Drone> drones,
                List<DroneDynamics> dynamics) {

            this.drones = drones;
            this.dynamics = dynamics;
        }

        public List<Drone> getDrones() {
            return drones;
        }

        public List<DroneDynamics> getDynamics() {
            return dynamics;
        }
    }

    /**
     * Calculates and updates the statistics displayed on the dashboard.
     * 
     * @param drones the drones used to calculate the statistics
     * @param dynamics the drone dynamics used to calculate the statistics
    */
    private void updateMetrics(List<Drone> drones, List<DroneDynamics> dynamics) {

        int total = metrics.getTotalDrones(drones);
        int active = metrics.getActiveDrones(dynamics);
        int lowBattery = metrics.getLowBatteryCount(dynamics);
        double averageSpeed = metrics.getAverageSpeed(dynamics);

        totalDronesValue.setText(String.valueOf(total));
        activeDronesValue.setText(String.valueOf(active));
        lowBatteryValue.setText(String.valueOf(lowBattery));
        averageSpeedValue.setText(String.valueOf(averageSpeed));
    }

    /**
     * Logs an error and displays an error message to the user.
     * 
     * @param message the error message to display
     * @param exception the exception that caused the error
     */
    private void showError(String message, Exception exception) {
        LOGGER.log(Level.SEVERE, "Could not load dashboard: " + message, exception);

        JOptionPane.showMessageDialog(
                this,
                message,
                "Dashboard Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
    //-----------------------------------------------------------------------

    //------Everything here is for the search function-----------------------

    /** Searches for drones by ID or serial number and updates the table with matching results. */
    private void searchDrones() {

        String searchString = searchField.getText().trim().toLowerCase();

        List<DroneDynamics> filteredSearchDynamics = new ArrayList<>();

        for (DroneDynamics dynamic : LatestDynamicsList) {

            Drone drone = dynamic.getDroneOBJ();

            if (drone == null) {
                continue; 
            }

            String id = String.valueOf(drone.getId()).toLowerCase();
            String serialNumber = drone.getSerialNumber().toLowerCase();

            if (id.contains(searchString) || serialNumber.contains(searchString)) {
                filteredSearchDynamics.add(dynamic);
            }

        }
        LOGGER.info( "Search completed. Results: " + filteredSearchDynamics.size());

        updateTable(dronesList, filteredSearchDynamics);

    }
    
    /**Highlights matching search text in the dashboard table.*/
    
    //Add text highlighting feature to the search results in the table
    private class HighlighRenderer extends JLabel implements javax.swing.table.TableCellRenderer {


        /**
         * Renders a table cell and highlights text matching the current search value.
         * 
         * @param table the table containing the cell
         * @param value the value of the cell
         * @param isSelected whether the cell is selected
         * @param hasFocus whether the cell has focus
         * @param row the row of the cell
         * @param column the column of the cell
         * @return the component used to render the cell
        */
        @Override
        public Component getTableCellRendererComponent(JTable table, 
                                                        Object value, 
                                                        boolean isSelected, 
                                                        boolean hasFocus, 
                                                        int row, int column) {

            String text = value == null ? "" : value.toString();
                                                            
            setText(highlightText(text));

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }

            setOpaque(true);

            return this;

        }

        /**
         *  Highlights occurrences of the current search value in the given text.
         * @param text the text to process
         * @return the text with matching search values highlighted
         */
        private String highlightText(String text) {

            if (currentSearchString.isEmpty()) {
                return text;
            }

            String search = currentSearchString;

            String lowerText = text.toLowerCase();
            String lowerSearch = search.toLowerCase();

            StringBuilder highlighted = new StringBuilder();

            int start = 0;
            int index;

            while ((index = lowerText.indexOf(lowerSearch, start)) != -1) {
                highlighted.append(text, start, index);

                highlighted.append("<span style='background-color: yellow;'>");
                highlighted.append(text, index, index + search.length());
                highlighted.append("</span>");

                start = index + search.length();
            }

            highlighted.append(text.substring(start));

            return "<html>" + highlighted + "</html>";

        }

    }

    //-----------------------------------------------------------------------------



    //---------------Everything here is for the filter function--------------------
    /**
     * Filters drone dynamics based on the selected filter option.
     * 
     * @param dynamics the drone dynamics to filter
     * @param filter the selected filter option
     * @return the filtered list of drone dynamics
    */
    private List<DroneDynamics> filterDynamics(List<DroneDynamics> dynamics, String filter) {

        List<DroneDynamics> filtered = new ArrayList<>();

        switch (filter) {
            case "All":
                filtered.addAll(dynamics);
                break;

            case "Active":
                for (DroneDynamics dynamic : dynamics) {
                    if (dynamic.getStatus() == DroneStatus.ON) {
                        filtered.add(dynamic);
                    }
                }
                break;

            case "Inactive":
                for (DroneDynamics dynamic : dynamics) {
                    if (dynamic.getStatus() == DroneStatus.OFF) {
                        filtered.add(dynamic);
                    }
                }
                break;

            case "Low Battery":
                filtered.addAll(metrics.getLowBatteryDrones(dynamics));
                break;
        }

        return filtered;

    }

    
    /**
     * Sorts the drone dynamics by drone ID and updates the dashboard table.
     * 
     * @param drones the list of drones
     * @param dynamics the drone dynamics to display
    */
    private void updateTable(List<Drone> drones, List<DroneDynamics> dynamics) {

        tableModel.setRowCount(0);

        List<DroneDynamics> sortedDynamics = new ArrayList<>(dynamics);

        sortedDynamics.sort(Comparator.comparingInt(dynamic -> dynamic.getDroneOBJ().getId()));

        for (DroneDynamics dynamic : sortedDynamics) {

            Drone drone = dynamic.getDroneOBJ();

            tableModel.addRow(new Object[]{
                    drone.getId(),
                    drone.getSerialNumber(),
                    dynamic.getStatus(),
                    dynamic.getBatteryStatus(),
                    dynamic.getSpeed()
            });
        }
    }

}
