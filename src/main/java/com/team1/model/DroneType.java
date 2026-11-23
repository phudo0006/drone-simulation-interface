package com.team1.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the type of a drone with specific characteristics.
 * @author Hoang Dinh Bach Nguyen
 */
public class DroneType {

    //Attributes of 1 DroneType
    private int id;
    private String manufacturer;
    private String typename;
    private int weight;

    @JsonProperty("max_speed")
    private int maxSpeed;

    @JsonProperty("battery_capacity")
    private int batteryCapacity;

    @JsonProperty("control_range")
    private int controlRange;
    
    @JsonProperty("max_carriage")
    private int maxCarriage;


    /** Empty Constructor */
    public DroneType(){};

    /**
     * Constructs a DroneType object with the specified attributes.
     * @param id the unique identifier of the drone type
     * @param manufacturer the manufacturer of the drone type
     * @param typename the name of the drone type
     * @param weight the weight of the drone type
     * @param maxSpeed the maximum speed of the drone type
     * @param batteryCapacity the battery capacity of the drone type
     * @param controlRange the control range of the drone type
     * @param maxCarriage the maximum carriage capacity of the drone type
    */
    public DroneType(int id, 
                     String manufacturer, 
                     String typename, 
                     int weight,
                     int maxSpeed, 
                     int batteryCapacity, 
                     int controlRange, 
                     int maxCarriage) {

        this.id = id;
        this.manufacturer = manufacturer;
        this.typename = typename;
        this.weight = weight;
        this.maxSpeed = maxSpeed;
        this.batteryCapacity = batteryCapacity;
        this.controlRange = controlRange;
        this.maxCarriage = maxCarriage;
    }


    //Getters
    public int getId() {
        return id;
    }
    public String getManufacturer() {
        return manufacturer;
    }
    public String getTypename() {
        return typename;
    }
    public int getWeight() {
        return weight;
    }
    public int getMaxSpeed() {
        return maxSpeed;
    }
    public int getBatteryCapacity() {
        return batteryCapacity;
    }
    public int getControlRange() {
        return controlRange;
    }
    public int getMaxCarriage() {
        return maxCarriage;
    }


    //Setters
    public void setId(int id) {
        this.id = id;
    }
    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }
    public void setTypename(String typename) {
        this.typename = typename;
    }
    public void setWeight(int weight) {
        this.weight = weight;
    }
    public void setMaxSpeed(int maxSpeed) {
        this.maxSpeed = maxSpeed;
    }
    public void setBatteryCapacity(int batteryCapacity) {
        this.batteryCapacity = batteryCapacity;
    }
    public void setControlRange(int controlRange) {
        this.controlRange = controlRange;
    }
    public void setMaxCarriage(int maxCarriage) {
        this.maxCarriage = maxCarriage;
    }
    /**
     * @return a string representation of the DroneType object
    */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("DroneType{");
        sb.append("id=").append(id);
        sb.append(", manufacturer=").append(manufacturer);
        sb.append(", typename=").append(typename);
        sb.append(", weight=").append(weight);
        sb.append(", maxSpeed=").append(maxSpeed);
        sb.append(", batteryCapacity=").append(batteryCapacity);
        sb.append(", controlRange=").append(controlRange);
        sb.append(", maxCarriage=").append(maxCarriage);
        sb.append('}');
        return sb.toString();
    }

    

}
