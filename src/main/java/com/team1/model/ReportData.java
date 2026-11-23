package com.team1.model;

/**
 * Represents the report data for drones, including statistics and metrics.
 * @author Minh Phu Do
 */
public class ReportData {

    private int totalDrones;
    private int activeDrones;
    private int inactiveDrones;
    private int lowBatteryCount;
    private int highBatteryCount;
    private double averageSpeed;
    private double averageBatteryLevel;
    private int maximumSpeed;
    private int minimumSpeed;


    /**
     * Constructs a ReportData object with the specified attributes.
     * @param totalDrones the total number of drones
     * @param activeDrones the number of active drones
     * @param inactiveDrones the number of inactive drones
     * @param lowBatteryCount the count of drones with low battery
     * @param highBatteryCount the count of drones with high battery
     * @param averageSpeed the average speed of the drones
     * @param averageBatteryLevel the average battery level of the drones
     * @param maximumSpeed the maximum speed recorded among the drones
     * @param minimumSpeed the minimum speed recorded among the drones
    */
    public ReportData(
            int totalDrones,
            int activeDrones,
            int inactiveDrones,
            int lowBatteryCount,
            int highBatteryCount,
            double averageSpeed,
            double averageBatteryLevel,
            int maximumSpeed,
            int minimumSpeed
    ) {
        this.totalDrones = totalDrones;
        this.activeDrones = activeDrones;
        this.inactiveDrones = inactiveDrones;
        this.lowBatteryCount = lowBatteryCount;
        this.highBatteryCount = highBatteryCount;
        this.averageSpeed = averageSpeed;
        this.averageBatteryLevel = averageBatteryLevel;
        this.maximumSpeed = maximumSpeed;
        this.minimumSpeed = minimumSpeed;
    }

    // Getters
    public int getTotalDrones() {
        return totalDrones;
    }

    public int getActiveDrones() {
        return activeDrones;
    }

    public int getInactiveDrones() {
        return inactiveDrones;
    }

    public int getLowBatteryCount() {
        return lowBatteryCount;
    }

    public int getHighBatteryCount() {
        return highBatteryCount;
    }

    public double getAverageSpeed() {
        return averageSpeed;
    }

    public double getAverageBatteryLevel() {
        return averageBatteryLevel;
    }

    public int getMaximumSpeed() {
        return maximumSpeed;
    }

    public int getMinimumSpeed() {
        return minimumSpeed;
    }

}
