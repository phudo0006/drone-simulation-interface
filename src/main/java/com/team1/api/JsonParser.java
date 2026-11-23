package com.team1.api;

import java.io.IOException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.team1.model.Drone;
import com.team1.model.DroneDynamics;
import com.team1.model.DroneType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Parses JSON responses from the API server into Java objects.
 * Uses the Jackson library to deserialize JSON strings into specific Java classes.
 * @author Minh Phu Do, Hoang Dinh Bach Nguyen
*/
public class JsonParser {

  private final ObjectMapper mapper;

  /**
   * Creates a JSON parser and configures it to support Java date and time types.
   */
  public JsonParser() {
    mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
  }

  /**
   * Parses a JSON response containing a paginated list of drones.
   *
   * @param json the JSON response
   * @return the parsed page of drones
   * @throws IOException if the JSON cannot be parsed
   */
  public Pagination<Drone> parseDronePage(String json) throws IOException {
    return mapper.readValue(json, new TypeReference<Pagination<Drone>>() {});
  }

  /**
   * Parses a JSON response containing a paginated list of drone types.
   *
   * @param json the JSON response
   * @return the parsed page of drone types
   * @throws IOException if the JSON cannot be parsed
   */
  public Pagination<DroneType> parseDroneTypePage(String json) throws IOException {
    return mapper.readValue(json, new TypeReference<Pagination<DroneType>>() {});
  }

  /**
   * Parses a JSON response containing a paginated list of drone dynamics.
   *
   * @param json the JSON response
   * @return the parsed page of drone dynamics
   * @throws IOException if the JSON cannot be parsed
   */
  public Pagination<DroneDynamics> parseDroneDynamicsPage(String json) throws IOException {
    return mapper.readValue(json, new TypeReference<Pagination<DroneDynamics>>() {});
  }

  /**
   * Parses a JSON response into a drone type object.
   *
   * @param json the JSON response
   * @return the parsed drone type
   * @throws IOException if the JSON cannot be parsed
   */
  public DroneType parserDroneType(String json) throws IOException {
    return mapper.readValue(json, DroneType.class);
  }

  /**
   * Parses a JSON response into a drone object.
   *
   * @param json the JSON response
   * @return the parsed drone
   * @throws IOException if the JSON cannot be parsed
   */
  public Drone parserDrone(String json) throws IOException {
    return mapper.readValue(json, Drone.class);
  }
  
}