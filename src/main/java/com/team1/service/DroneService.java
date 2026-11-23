package com.team1.service;

import com.team1.api.ApiClient;
import com.team1.api.ApiException;
import com.team1.api.JsonParser;
import com.team1.model.DroneType;
import com.team1.model.Drone;
import com.team1.model.DroneDynamics;
import com.team1.api.Pagination;
import com.team1.gui.DynamicsPanel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import java.util.logging.Logger;
import java.util.logging.Level;
/**
 * Provides methods to interact with the API server for drone-related data.
 * Handles API requests, response parsing, and data enrichment for drones, drone types, and drone dynamics.
 * @author Minh Phu Do, Hoang Dinh Bach Nguyen
*/
public class DroneService {
    private static final Logger LOGGER = Logger.getLogger(DroneService.class.getName());
    
    private final ApiClient client;
    private final JsonParser parser;   
    

    
    /**
     * Constructor initializes the DroneService with the specified ApiClient.
     * @param client the ApiClient used to make API requests
     */
    public DroneService(ApiClient client){
        this.client = client;
        this.parser = new JsonParser();
    }
    
    /**
     * Retrieves a paginated list of drone types from the API.
     * @param limit the maximum number of drone types to retrieve
     * @param offset the starting point for pagination
     * @return a Pagination object containing the retrieved drone types
     * @throws ApiException if an error occurs while making the API request
     * @throws IOException if an error occurs while reading the API response
     */
    public Pagination<DroneType> getDroneTypes(int limit, int offset) throws  ApiException, IOException {

        validatePagination(limit, offset);

        String endpoint = "/api/dronetypes/?format=json&limit=" + limit + "&offset=" + offset;

        String response = client.get(endpoint);

        return parser.parseDroneTypePage(response);

    }

    /**
     * Retrieves a paginated list of drones from the API.
     * @param limit the maximum number of drones to retrieve
     * @param offset the starting point for pagination
     * @return a Pagination object containing the retrieved drones
     * @throws ApiException if an error occurs while making the API request
     * @throws IOException if an error occurs while reading the API response
     */

    public Pagination<Drone> getDrones(int limit, int offset) throws ApiException,  IOException {

        validatePagination(limit, offset);

        String endpoint = "/api/drones/?format=json&limit=" + limit + "&offset=" + offset;

        String response = client.get(endpoint);

        return attachDrone(response);

    }

    /**
     * Retrieves a paginated list of drone dynamics from the API.
     * @param limit the maximum number of drone dynamics to retrieve
     * @param offset the starting point for pagination
     * @return a Pagination object containing the retrieved drone dynamics
     * @throws ApiException if an error occurs while making the API request
     * @throws IOException if an error occurs while reading the API response
     */
    public Pagination<DroneDynamics> getDroneDynamicsPage(int limit, int offset) throws ApiException,  IOException {

        validatePagination(limit, offset);

        String endpoint = "/api/dronedynamics/?format=json&limit=" + limit + "&offset=" + offset;

        String response = client.get(endpoint);

        return attachDroneDynamic(response);
    }

    /**
     * Tests the connection to the API server by making a simple GET request.
     * @return the response from the API server as a String
     * @throws ApiException if an error occurs while making the API request
     */
    public String testAPIConnection() throws ApiException {
        return client.get("/api/?format=json");
    }

    
    /**
     * Retrieves the DroneType object from the API using the specified URL.
     * @param url the URL to retrieve the DroneType from
     * @return the DroneType object retrieved from the API
     * @throws ApiException if an error occurs while making the API request
     * @throws IOException if an error occurs while reading the API response
     */
    private DroneType getDroneType(String url) throws ApiException, IOException{
        if(url == null){
            throw new IllegalArgumentException("The url cannot be null");
        }

        String response =client.get(url);
        return parser.parserDroneType(response);
    }

    /**
     * Retrieves the Drone object from the API using the specified URL.
     * @param url the URL to retrieve the Drone from
     * @return the Drone object retrieved from the API
     * @throws ApiException if an error occurs while making the API request
     * @throws IOException if an error occurs while reading the API response
     */
    private Drone getDrone(String url) throws  ApiException, IOException{
        if(url == null){
            throw new IllegalArgumentException("The argument cannot be null");
        }

        String response =client.get(url);
        return parser.parserDrone(response);
    }

    /**
     * Attaches the DroneType to each Drone in the paginated response.
     * @param response the JSON response from the API containing the paginated drones
     * @return a Pagination object containing the drones with their DroneType attached
     * @throws IOException if an error occurs while reading the API response
     * @throws ApiException if an error occurs while making the API request
     */
    private Pagination<Drone> attachDrone(String response) throws IOException, ApiException {

        if(response == null){
            throw new IllegalArgumentException("The argument cannot be null");
        }
        Pagination<Drone> response2 = parser.parseDronePage(response);

        List<Drone> Dlist = response2.getResults();

        for (int i = 0; i < Dlist.size(); i++) {
            Dlist.get(i).setDroneType(getDroneType(Dlist.get(i).getDroneTypeString()));
        }
        return response2;
    }

    /**
     * Attaches the Drone object to each DroneDynamics in the paginated response.
     * @param response the JSON response from the API containing the paginated drone dynamics
     * @return a Pagination object containing the drone dynamics with their Drone attached
     * @throws IOException if an error occurs while reading the API response
     * @throws ApiException if an error occurs while making the API request
     */
    private Pagination<DroneDynamics> attachDroneDynamic(String response) throws IOException, ApiException {

        if(response == null){
            throw new IllegalArgumentException("The argument cannot be null");
        }

        Pagination<DroneDynamics> response2 = parser.parseDroneDynamicsPage(response);

        List<DroneDynamics> Dlist = response2.getResults();

        for(int i = 0; i < Dlist.size(); i++) {
            Dlist.get(i).setDroneOBJ(getDrone(Dlist.get(i).getDroneString()));
        }

        for(int i = 0; i < Dlist.size(); i++) {
            Dlist.get(i).getDroneOBJ().setDroneType(getDroneType(Dlist.get(i).getDroneOBJ().getDroneTypeString()));
        }

        return response2;
    }

    /**
     * Validates the pagination parameters for API requests.
     * @param limit the maximum number of items to retrieve
     * @param offset the starting point for pagination
     * @throws IllegalArgumentException if the limit is less than or equal to 0 or if the offset is less than 0
     */
    private void validatePagination(int limit, int offset){
        if(limit <= 0){
            throw new IllegalArgumentException("limit must be greater than 0");
        }
        if(offset < 0){
            throw new IllegalArgumentException("offset must be greater or equal to 0");
        }
    }


    /* -----------------Only usable if the record is sorted ascending by time----------------- */
    
    /**
     * Retrieves the latest page of drone dynamics from the API.
     * @return a Pagination object containing the latest drone dynamics
     * @throws ApiException if an error occurs while making the API request
     * @throws IOException if an error occurs while reading the API response
     */

    public Pagination<DroneDynamics> getLatestDynamicsPage() throws ApiException, IOException {

        Pagination<DroneDynamics> firstPage = getDroneDynamicsPage(30, 0);

        int total = firstPage.getCount();

        int lastPageOffset = total - 30;

        Pagination<DroneDynamics> lastPage = getDroneDynamicsPage(30, lastPageOffset);

        return lastPage;

    }


    /* ---------------Test method to get latest dynamics for all drones------------------ */
    
    /**
     * Retrieves all drone dynamics from the API, handling pagination to collect all records.
     * @return a list of all DroneDynamics objects retrieved from the API
     * @throws ApiException if an error occurs while making the API request
     * @throws IOException if an error occurs while reading the API response
     */
    
    public List<DroneDynamics> getAllDroneDynamics() throws ApiException, IOException {

        List<DroneDynamics> allDynamics = new ArrayList<>();

        Pagination<DroneDynamics> firstPage = getDroneDynamicsPage(100, 0);

        int total = firstPage.getCount();

        allDynamics.addAll(firstPage.getResults());

        for (int offset = 100; offset < total; offset += 100) {

            LOGGER.info("Loading dynamics: offset " + offset);

            Pagination<DroneDynamics> page =
                    getDroneDynamicsPage(100, offset);

            allDynamics.addAll(page.getResults());
        }

        LOGGER.info("Loaded " + allDynamics.size() + " dynamics records.");

        return allDynamics;
    }
    /*-----------cant use because too slow--------------- */
}
