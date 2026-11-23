package com.team1.model;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Represents the dynamic state of a drone at a specific point in time.
 * @author Hoang Dinh Bach Nguyen
 */
public class DroneDynamics {
    
    //Dynamics of 1 specific Drone at 1 point in time

    private OffsetDateTime timestamp;

    @JsonIgnore
    private Drone droneOBJ;

    @JsonProperty("drone")
    private String droneString;

    private int speed;

    @JsonProperty("align_roll")
    private double alignRoll;

    @JsonProperty("align_pitch")
    private double alignPitch;

    @JsonProperty("align_yaw")
    private double alignYaw;

    private double longitude;
    private double latitude;

    @JsonProperty("battery_status")
    private int batteryStatus;
    
    @JsonProperty("last_seen")
    private OffsetDateTime lastSeen;
    private DroneStatus status;

    /** Empty Constructor*/
    public DroneDynamics() {
    } 

    /**
     * Constructs a DroneDynamics object with the specified attributes.
     * @param timestamp the timestamp of the drone dynamics data
     * @param droneString the identifier of the drone as a string
     * @param speed the speed of the drone
     * @param alignRoll the roll alignment of the drone
     * @param alignPitch the pitch alignment of the drone
     * @param alignYaw the yaw alignment of the drone
     * @param longitude the longitude coordinate of the drone
     * @param latitude the latitude coordinate of the drone
     * @param batteryStatus the battery status of the drone
     * @param lastSeen the last seen timestamp of the drone
     * @param status the current status of the drone
    */
    public DroneDynamics(
                         OffsetDateTime timestamp,
                         String droneString,
                         int speed, 
                         double alignRoll,
                         double alignPitch,
                         double alignYaw,
                         double longitude, 
                         double latitude, 
                         int batteryStatus, 
                         OffsetDateTime lastSeen,
                         DroneStatus status) {

        this.timestamp = timestamp;
        this.droneString = droneString;
        this.speed = speed;
        this.alignRoll = alignRoll;
        this.alignPitch = alignPitch;
        this.alignYaw = alignYaw;
        this.longitude = longitude;
        this.latitude = latitude;
        this.batteryStatus = batteryStatus;
        this.lastSeen = lastSeen;
        this.status = status;
    }

    //Getters
    public OffsetDateTime getTimestamp() {
        return timestamp;
    }
    public Drone getDroneOBJ() {
        return droneOBJ;
    }
    public String getDroneString() {return droneString;}
    public int getSpeed() {
        return speed;
    }
    public double getAlignmentRoll() {
        return alignRoll;
    }
    public double getControlRange() {
        return alignPitch;
    }
    public double getAlignmentYaw() {
        return alignYaw;
    }
    public double getLongitude() {
        return longitude;
    }
    public double getLatitude() {
        return latitude;
    }
    public int getBatteryStatus() {
        return batteryStatus;
    }
    public OffsetDateTime getLastSeen() {
        return lastSeen;
    }
    public DroneStatus getStatus() {
        return status;
    }

    //Setters
    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setDroneOBJ(Drone droneOBJ) {
        this.droneOBJ = droneOBJ;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }
    public void setAlignmentRoll(double alignRoll) {
        this.alignRoll = alignRoll;
    }
    public void setControlRange(double alignPitch) {
        this.alignPitch = alignPitch;
    }
    public void setAlignmentYaw(double alignYaw) {
        this.alignYaw = alignYaw;
    }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    public void setBatteryStatus(int batteryStatus) {
        this.batteryStatus = batteryStatus;
    }
    public void setLastSeen(OffsetDateTime lastSeen) {
        this.lastSeen = lastSeen;
    }
    public void setStatus(DroneStatus status) {
        this.status = status;
    }

    /**
     * @return a string representation of the DroneDynamics object.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("DroneDynamics{");
        sb.append("timestamp=").append(timestamp);
        sb.append(", drone=").append(droneOBJ);
        sb.append(", speed=").append(speed);
        sb.append(", alignmentRoll=").append(alignRoll);
        sb.append(", controlRange=").append(alignPitch);
        sb.append(", alignmentYaw=").append(alignYaw);
        sb.append(", longitude=").append(longitude);
        sb.append(", latitude=").append(latitude);
        sb.append(", batteryStatus=").append(batteryStatus);
        sb.append(", lastSeen=").append(lastSeen);
        sb.append(", status=").append(status);
        sb.append('}');
        return sb.toString();
    }



}
