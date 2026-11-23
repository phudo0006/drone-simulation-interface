package com.team1.model;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Represents a drone with its attributes and metadata.
 * @author Minh Phu Do, Hoang Dinh Bach Nguyen
*/

public class Drone {
    
    //Attributes of 1 specific Drone
    private int id;

    @JsonIgnore
    private DroneType droneTypeOBJ;

    @JsonProperty("dronetype")
    private String droneTypeString;

    @JsonProperty("serialnumber")
    private String serialNumber;

    @JsonProperty("carriage_weight")
    private int carriageWeight;

    @JsonProperty("carriage_type")
    private CarriageType carriageType;
    
    private OffsetDateTime created;

    /**Empty Constructor */
    public Drone() {} 


    /**
     * Constructs a Drone object with the specified attributes.
     * @param id the unique identifier of the drone
     * @param droneType the type of the drone as a string
     * @param serialNumber the serial number of the drone
     * @param carriageWeight the weight of the drone's carriage
     * @param carriageType the type of the drone's carriage
     * @param created the creation timestamp of the drone
     *  
    */
    public Drone(int id, 
                 String droneType,
                 String serialNumber, 
                 int carriageWeight, 
                 CarriageType carriageType, 
                 OffsetDateTime created) {

        this.id = id;
        this.droneTypeString = droneType;
        this.serialNumber = serialNumber;
        this.carriageWeight = carriageWeight;
        this.carriageType = carriageType;
        this.created = created;
    }

    
    //Getters
    public int getId() {
        return id;
    }
    public DroneType getDroneType() {
        return droneTypeOBJ;
    }
    public String getDroneTypeString() {
        return droneTypeString;
    }
    public String getSerialNumber() {
        return serialNumber;
    }
    public int getCarriageWeight() {
        return carriageWeight;
    }
    public CarriageType getCarriageType() {
        return carriageType;
    }
    public OffsetDateTime getCreated() {
        return created;
    }

    //Setters
    public void setId(int id) {
        this.id = id;
    }
    public void setDroneType(DroneType droneType) {
        this.droneTypeOBJ = droneType;
    }
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }
    public void setCarriageWeight(int carriageWeight) {
        this.carriageWeight = carriageWeight;
    }
    public void setCarriageType(CarriageType carriageType) {
        this.carriageType = carriageType;
    }
    public void setCreated(OffsetDateTime created) {
        this.created = created;
    }

    /**
     * @return a string representation of the Drone object
    */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Drone{");
        sb.append("id=").append(id);
        sb.append(", droneType=").append(droneTypeOBJ);
        sb.append(", created=").append(created);
        sb.append(", serialNumber=").append(serialNumber);
        sb.append(", carriageWeight=").append(carriageWeight);
        sb.append(", carriageType=").append(carriageType);
        sb.append('}');
        return sb.toString();
    }

    
}

