
package com.team1.service;

import com.team1.model.Drone;
import com.team1.model.DroneDynamics;
import com.team1.model.DroneStatus;

import java.util.ArrayList;
import java.util.List;
/**
 * Provides methods to calculate various metrics and statistics related to drones and their dynamics.
 * This class is used to analyze drone data and generate insights for the dashboard.
 *
 *  @author Hoang Dinh Bach Nguyen
 * 
*/
public class DashboardMetrics {

  private static final double LOW_BATTERY_THRESHOLD = 20.0;
  private static final double HIGH_BATTERY_THRESHOLD = 80.0;

  /**
   * Calculates the total number of drones.
   * @param drone the list of drones
   * @return the total number of drones
   */
  public int getTotalDrones(List<Drone> drone) {
    return drone.size();
  }

  /**
   * Calculates the number of active drones based on their dynamics.
   * @param dynamics the list of drone dynamics
   * @return count the number of active drones
   */
  public int getActiveDrones(List<DroneDynamics> dynamics) {

    if(dynamics == null || dynamics.isEmpty()) {
      return 0;
    }

    int count = 0;

    for (DroneDynamics dynamic : dynamics) {
      if(dynamic.getStatus() == null){
        continue;
      }

      if (dynamic.getStatus() == DroneStatus.ON) {
        count++;
      }
    }

    return count;
  }

  /**
   * Calculates the number of inactive drones based on their dynamics.
   * @param droneDynamics the list of drone dynamics
   * @return count the number of inactive drones
   */
  public int getInactiveDrones(List<DroneDynamics> droneDynamics){
    if(droneDynamics == null || droneDynamics.isEmpty()) {
      return 0;
    }

    int count = 0;
    for(int i = 0; i < droneDynamics.size(); i++){
      if(droneDynamics.get(i).getStatus() == null){
        continue;
      }
      if(droneDynamics.get(i).getStatus() == DroneStatus.OFF){
        count++;
      }
    }

    return count;
  }
  
/**
   * Filters the list of drone dynamics to include only those with low battery levels.
   * @param dynamics the list of drone dynamics
   * @return a list of DroneDynamics objects with low battery levels
   */
  public List<DroneDynamics> getLowBatteryDrones(List<DroneDynamics> dynamics) {

      List<DroneDynamics> result = new ArrayList<>();

      for (DroneDynamics dynamic : dynamics) {

          if (calculateBatteryPercentage(dynamic) < LOW_BATTERY_THRESHOLD) {
              result.add(dynamic);
          }
      }

      return result;
  }

  /**
   * Filters the list of drone dynamics to include only those with high battery levels.
   * @param dynamics the list of drone dynamics
   * @return a list of DroneDynamics objects with high battery levels
   */
  public List<DroneDynamics> getHighBatteryDrones(List<DroneDynamics> dynamics) {

    List<DroneDynamics> result = new ArrayList<>();

    for (DroneDynamics dynamic : dynamics) {

      if (calculateBatteryPercentage(dynamic) > HIGH_BATTERY_THRESHOLD) {
        result.add(dynamic);
      }
    }

    return result;
  }


  /**
   * Calculates the number of drones with low battery levels based on their dynamics.
   * @param dynamics the list of drone dynamics
   * @return count the number of drones with low battery levels
   */
  public int getLowBatteryCount(List<DroneDynamics> dynamics) {

    if(dynamics == null || dynamics.isEmpty()) {
      return 0;
    }
    int count = 0;

    for (DroneDynamics dynamic : dynamics) {
      if (calculateBatteryPercentage(dynamic) < LOW_BATTERY_THRESHOLD) {
        count++;
      }
    }

    return count;
  }

  /**
   * Calculates the number of drones with high battery levels based on their dynamics.
   * @param dynamics the list of drone dynamics
   * @return count the number of drones with high battery levels
   */
  public int getHighBatteryCount(List<DroneDynamics> dynamics) {
    if(dynamics == null || dynamics.isEmpty()) {
      return 0;
    }

    int count = 0;
    for (DroneDynamics dynamic : dynamics) {
      if (calculateBatteryPercentage(dynamic) > HIGH_BATTERY_THRESHOLD) {
        count++;
      }
    }

    return count;
  }

  /**
   * Calculates the average speed of drones based on their dynamics.
   * @param dynamics the list of drone dynamics
   * @return the average speed of the drones
   */
  public double getAverageSpeed(List<DroneDynamics> dynamics) {

    if (dynamics == null || dynamics.isEmpty()) {
      return 0;
    }

    double sum = 0;
    int count = 0;

    for (DroneDynamics dynamic : dynamics) {
      sum += dynamic.getSpeed();
      count++;
    }

    return Math.round((sum / count) * 100.0) / 100.0;
  }

  /**
   * Calculates the average battery level of drones based on their dynamics.
   * @param dynamics the list of drone dynamics
   * @return the average battery level of the drones
   */
  public double getAverageBatteryLevel(List<DroneDynamics> dynamics) {

    if(dynamics == null || dynamics.isEmpty()) {
      return 0;
    }

    double sum = 0;
    int count = 0;

    for(int i = 0; i < dynamics.size(); i++) {
      if(dynamics.get(i) == null){
        continue;
      }
      sum += calculateBatteryPercentage(dynamics.get(i));
      count++;
    }

    if(count == 0) {
      return 0;
    }
    return sum / count;
  }

  /**
   * Calculates the maximum speed recorded among the drones based on their dynamics.
   * @param dynamics the list of drone dynamics
   * @return the maximum speed recorded among the drones
   */
  public int getMaximumSpeed(List<DroneDynamics> dynamics) {
    if(dynamics == null || dynamics.isEmpty()) {
      return 0;
    }

    int max = 0;

    for(int i = 0; i < dynamics.size(); i++) {
      if(dynamics.get(i) ==  null) {
        continue;
      }

      if(dynamics.get(i).getSpeed() > max) {
        max = dynamics.get(i).getSpeed();
      }
    }

    return max;
  }

  /**
   * Calculates the minimum speed recorded among the drones based on their dynamics.
   * @param dynamics the list of drone dynamics
   * @return the minimum speed recorded among the drones
   */
  public int getMinimumSpeed(List<DroneDynamics> dynamics) {
    if(dynamics == null || dynamics.isEmpty()) {
      return 0;
    }

    Integer min = null;

    for(int i = 0; i < dynamics.size(); i++) {
      if(dynamics.get(i) ==  null) {
        continue;
      }

      if(min == null || dynamics.get(i).getSpeed() < min) {
        min = dynamics.get(i).getSpeed();
      }
    }

    if(min == null) {
      return 0;
    }
    return min;
  }

/**
   * Calculates the battery percentage of a drone based on its dynamics.
   * @param droneDynamic the DroneDynamics object containing the drone's data
   * @return the battery percentage of the drone
   * @throws IllegalArgumentException if the DroneDynamics object is null or if the battery capacity is less than or equal to zero
   * @throws IllegalStateException if the DroneDynamics object does not have an associated Drone or if the Drone does not have an associated DroneType
   */
  private double calculateBatteryPercentage(DroneDynamics droneDynamic){

    if (droneDynamic == null) {
      throw new IllegalArgumentException(
              "DroneDynamics cannot be null"
      );
    }

    if (droneDynamic.getDroneOBJ() == null) {
      throw new IllegalStateException(
              "DroneDynamics has no Drone"
      );
    }

    if (droneDynamic.getDroneOBJ().getDroneType() == null) {
      throw new IllegalStateException(
              "Drone has no DroneType"
      );
    }

    int batteryCapacity = droneDynamic.getDroneOBJ().getDroneType().getBatteryCapacity();

    if(batteryCapacity <= 0){
      throw new  IllegalArgumentException("Battery capacity cannot be 0");
    }

    return (double) droneDynamic.getBatteryStatus() / batteryCapacity * 100;
  }


  
}

