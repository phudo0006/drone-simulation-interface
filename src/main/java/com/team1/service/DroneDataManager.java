package com.team1.service;

import com.team1.model.Drone;
import com.team1.model.CarriageType;
import com.team1.model.DroneDynamics;
import com.team1.model.DroneType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides methods to manage and manipulate drone data, including searching, filtering, and sorting operations.
 * @author Minh Phu Do
*/
public class DroneDataManager {

    /** Empty Constructor */
    public DroneDataManager(){    }

    /**
     * Finds a drone by its unique identifier from a list of drones.
     * @param id the unique identifier of the drone
     * @param Dlist the list of drones to search
     * @return the Drone object with the specified id, or null if not found
     */
    public Drone findDroneById(int id, List<Drone> Dlist) {

        for(int i = 0; i < Dlist.size(); i++){
            if(Dlist.get(i).getId() ==  id && Dlist.get(i) != null){
                return  Dlist.get(i);
            }
        }
        return null;
    }


    /**
     * Finds a drone type by its unique identifier from a list of drone types.
     * @param id the unique identifier of the drone type
     * @param dlist the list of drone types to search
     * @return the DroneType object with the specified id, or null if not found
     */
    public DroneType findDroneTypeById(int id, List<DroneType> dlist){

        for(int i = 0; i < dlist.size(); i++){
            if(dlist.get(i).getId() == id && dlist.get(i) != null){
                return dlist.get(i);
            }
        }
        return null;

    }

    /**
     * Filters the list of drones by a specific carriage type.
     * @param Dlist the list of drones to filter
     * @param CT the carriage type to filter by
     * @return a list of Drone objects that match the specified carriage type
     */
    public List<Drone> filterByCarriageType(List<Drone> Dlist, CarriageType CT){

        List<Drone> store = new ArrayList<>();
        for(int i = 0; i < Dlist.size(); i++){
            if(Dlist.get(i) == null){
                continue;
            }
            if(Dlist.get(i).getCarriageType() == CT){
                store.add(Dlist.get(i));
            }
        }

        return  store;

    }

    /**
     * Filters the list of drones by a specific drone type.
     * @param Dlist the list of drones to filter
     * @param DT1 the drone type to filter by
     * @return a list of Drone objects that match the specified drone type
     */
    public List<Drone> filterByDroneType(List<Drone> Dlist, DroneType DT1){

        List<Drone> store = new ArrayList<>();

        if(DT1 == null){
            return store;
        }

        for(int i = 0; i < Dlist.size(); i++){

            if(Dlist.get(i).getDroneType() == null || Dlist.get(i) == null){
                continue;
            }
            if(Dlist.get(i).getDroneType().getId() == DT1.getId() && Dlist.get(i) != null){
                store.add(Dlist.get(i));
            }
        }
        return  store;
    }


    /**
     * Sorts the list of drones by their carriage weight.
     * @param Dlist the list of drones to sort
     * @return a new list of drones sorted by carriage weight
     */
    public List<Drone> sortByCarriageWeight(List<Drone> Dlist){

        List<Drone> store = new ArrayList<>(Dlist);
        store.sort(Comparator.comparingInt(Drone::getCarriageWeight)); //add.reversed() when the reversing happens
        return store;

    }

    /**
     * Sorts the list of drone types by their maximum speed.
     * @param Dlist the list of drone types to sort
     * @return a new list of drone types sorted by maximum speed
     */
    public List<DroneType> sortByMaxSpeed(List<DroneType> Dlist){

        List<DroneType> store = new ArrayList<>(Dlist);
        store.sort(Comparator.comparingInt(DroneType::getMaxSpeed));
        return store;

    }

    /**
     * Sorts the list of drone types by their battery capacity.
     * @param Dlist the list of drone types to sort
     * @return a new list of drone types sorted by battery capacity.
     */
    public List<DroneType> sortByBatteryCapacity(List<DroneType> Dlist){

        List<DroneType> store = new ArrayList<>(Dlist);
        store.sort(Comparator.comparingInt(DroneType::getBatteryCapacity));
        return store;
    }

    /**
     * Sorts the list of drone types by their maximum carriage capacity.
     * @param Dlist the list of drone types to sort
     * @return a new list of drone types sorted by maximum carriage capacity
     */ 
    public List<DroneType> sortByMaxCarriage(List<DroneType> Dlist){

        List<DroneType> store = new ArrayList<>(Dlist);
        store.sort(Comparator.comparingInt(DroneType::getMaxCarriage));
        return store;
    }

    /**
     * Finds the latest dynamics record for the specified drone.
     * 
     *  @param Dlist the list of drone dynamics
     *  @param id the ID of the drone to search for
     *     @return the latest dynamics record for the drone or null if no matching record is found
    */
    public DroneDynamics findLatestDynamicsByDroneId(List<DroneDynamics> Dlist, int id){

        DroneDynamics TempDD = null;
        for(int i = 0; i < Dlist.size(); i++){
            if(Dlist.get(i) == null){
                continue;
            }
            if(Dlist.get(i).getDroneOBJ() == null){
                continue;
            }
            if(Dlist.get(i).getDroneOBJ().getId() != id){
                continue;
            }
            if(Dlist.get(i).getTimestamp() == null){
                continue;
            }
            if(TempDD == null || Dlist.get(i).getTimestamp().isAfter(TempDD.getTimestamp())){
                TempDD = Dlist.get(i);
            }

        }
        return TempDD;
    }

    /**
     * Filters the list of drone dynamics by a specific drone ID.
     * @param Dlist the list of drone dynamics to filter
     * @param id the drone ID to filter by
     * @return a list of DroneDynamics objects that match the specified drone ID
     */
    public List<DroneDynamics> filterDynamicsByDroneId(List<DroneDynamics> Dlist, int id){

        if (Dlist == null) {
            throw new IllegalArgumentException("DroneDynamics list cannot be null");
        }

        List<DroneDynamics> store = new ArrayList<>();


        for(int i = 0; i < Dlist.size(); i++){
            if(Dlist.get(i) == null || Dlist.get(i).getDroneOBJ() == null){
                continue;
            }
            if(Dlist.get(i).getDroneOBJ().getId() == id){
                store.add(Dlist.get(i));
            }
        }

        return  store;

    }

    /**
     * Filters the list of drones by a specific carriage weight range.
     * @param Dlist the list of drones to filter
     * @param minWeight the minimum carriage weight
     * @param maxWeight the maximum carriage weight
     * @return a list of Drone objects that have carriage weights within the specified range
     * @throws IllegalArgumentException if the minimum weight is greater than the maximum weight or if the drone list is null
     */
    public List<Drone> filterByCarriageWeightRange(List<Drone> Dlist, int minWeight, int  maxWeight){
        List<Drone> store = new ArrayList<>();

        if(maxWeight < minWeight){
            throw new IllegalArgumentException("Minimum weight cannot be greater than maximum weight");
        }

        if (Dlist == null) {
            throw new IllegalArgumentException("Drone list cannot be null");
        }

        for(int i = 0; i < Dlist.size(); i++){
            if(Dlist.get(i) == null){
                continue;
            }
            if(Dlist.get(i).getCarriageWeight() >= minWeight && Dlist.get(i).getCarriageWeight() <= maxWeight){
                store.add(Dlist.get(i));
            }

        }
        return  store;

    }

    /**
     * Retrieves the latest dynamics for each unique drone from a list of drone dynamics.
     * @param dynamics the list of drone dynamics
     * @return a list of DroneDynamics objects representing the latest dynamics for each unique drone
     */
    public List<DroneDynamics> getLatestDynamicsForEachDrone(List<DroneDynamics> dynamics) {

        Map<Integer, DroneDynamics> latest = new HashMap<>();

        for (DroneDynamics current : dynamics) {

            int droneId = current.getDroneOBJ().getId();
            DroneDynamics existing = latest.get(droneId);

            if (existing == null || current.getTimestamp().isAfter(existing.getTimestamp())) {
                latest.put(droneId, current);
            }
        }

        return new ArrayList<>(latest.values());
    }


}
