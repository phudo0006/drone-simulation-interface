package com.team1.service;

import com.team1.model.ReportData;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Formats the report data into a human-readable string representation.
 * @author Minh Phu Do
 */
public class ReportFormatter extends AbstractReportFormatter{

    /**
     * Formats the given ReportData into a structured string representation.
     * @param data the ReportData to format
     * @return a formatted string representing the report data
     * @throws IllegalArgumentException if the provided ReportData is null
     */
    @Override
    public String format(ReportData data) {

        String generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        if (data == null) {
            throw new IllegalArgumentException("Report data cannot be null");
        }

        return """
                DRONE SIMULATION REPORT
                
                Generated at: %s
                
                FLEET SUMMARY
                ------------------------------------------
                - Total drones: %d
                - Active drones: %d
                - Inactive drones: %d
                
                BATTERY STATUS
                ------------------------------------------
                - Low battery drones: %d
                - High battery drones: %d
                - Average battery level: %.2f%%
                
                SPEED STATISTICS
                ------------------------------------------
                - Average speed: %.2f km/h
                - Maximum speed: %d km/h
                - Minimum speed: %d km/h

                THE END
                """.formatted(
                generatedAt,
                data.getTotalDrones(),
                data.getActiveDrones(),
                data.getInactiveDrones(),
                data.getLowBatteryCount(),
                data.getHighBatteryCount(),
                data.getAverageBatteryLevel(),
                data.getAverageSpeed(),
                data.getMaximumSpeed(),
                data.getMinimumSpeed()
        );
    }
}
