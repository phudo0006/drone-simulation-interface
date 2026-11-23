package com.team1.service;

import com.team1.api.ApiException;
import com.team1.model.Drone;
import com.team1.model.DroneDynamics;
import com.team1.model.ReportData;
import com.team1.service.DroneDataManager;



import java.io.IOException;
import java.util.List;

/**
 * Generates report data by aggregating metrics and statistics related to drones and their dynamics.
 * This class interacts with the DroneService to retrieve drone data and uses DashboardMetrics to calculate various metrics.
 * @author Minh Phu Do
*/
public class ReportService {

    private final DashboardMetrics dashboardMetrics;
    private final DroneService service;
    private final DroneDataManager droneDataManager;
    
    /**
     * Constructs a ReportService with the specified DroneService.
     * @param service the DroneService used to retrieve drone data
     */
    public ReportService(DroneService service) {
        dashboardMetrics = new  DashboardMetrics();
        this.service = service;
        droneDataManager = new DroneDataManager();

    }

    /**
     * Generates a ReportData object containing aggregated metrics and statistics related to drones and their dynamics.
     * @return a ReportData object containing the calculated metrics
     * @throws ApiException if an error occurs while making API requests
     * @throws IOException if an error occurs while reading the API response
     */
    public ReportData generateReportData() throws ApiException, IOException {

        List<Drone> droneList =  service.getDrones(30, 0).getResults();
        List<DroneDynamics> droneDynamicsList = service.getLatestDynamicsPage().getResults();



        List<DroneDynamics> lastestDroneDynamicsList = droneDataManager.getLatestDynamicsForEachDrone(droneDynamicsList);

        int totalDrones = dashboardMetrics.getTotalDrones(droneList);
        int numActiveDrones = dashboardMetrics.getActiveDrones(lastestDroneDynamicsList);
        int numInactiveDrones =  dashboardMetrics.getInactiveDrones(lastestDroneDynamicsList);
        int lowBatteryCount = dashboardMetrics.getLowBatteryCount(lastestDroneDynamicsList);
        int highBatteryCount = dashboardMetrics.getHighBatteryCount(lastestDroneDynamicsList);
        double averageSpeed = dashboardMetrics.getAverageSpeed(lastestDroneDynamicsList);
        double averageBatteryLevel = dashboardMetrics.getAverageBatteryLevel(lastestDroneDynamicsList);
        int maximumSpeed = dashboardMetrics.getMaximumSpeed(lastestDroneDynamicsList);
        int minimumSpeed = dashboardMetrics.getMinimumSpeed(lastestDroneDynamicsList);

        ReportData data = new ReportData(totalDrones, numActiveDrones, numInactiveDrones, lowBatteryCount, highBatteryCount, averageSpeed, averageBatteryLevel, maximumSpeed, minimumSpeed);

        return data;


    }


}
