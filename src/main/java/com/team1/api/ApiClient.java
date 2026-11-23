package com.team1.api;



import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import com.team1.config.SettingConfig;

/**
 * MakesHTTP requests to the API server. 
 * Uses the base URL and token from the SettingConfig to construct the full URL for the request. 
 * 
 * @author Minh Phu Do
*/

public class ApiClient {
    private final String baseUrl;
    private final String token;

    /**
     * Constructor initializes the ApiClient with the specified base URL and token for authorization.
     * @param baseUrl the base URL of the API server
     * @param token the security token for authorization

     */
    public ApiClient(String baseUrl, String token){
        this.baseUrl = baseUrl;
        this.token = token;
    }

    /**
     * Constructor initializes the ApiClient with the specified SettingConfig object
     * The SettingConfig object must not be null; otherwise, an IllegalArgumentException is thrown.
     * 
     * @param config the SettingConfig object containing the base URL and token
     * @throws IllegalArgumentException if the SettingConfig object is null
    */
    public ApiClient(SettingConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("Configuration must not be null.");
        }

        this.baseUrl = config.getBaseUrl();
        this.token = config.getTokenAuthorizationHeader();
    }

    
    /**
     * Sends a GET request to the specified URL and returns the response as a String.
     * @param Url the URL to send the GET request to
     * @throws ApiException if the request fails or the response code is not 200 (OK)
     * @return the response from the API server as a String
    */
    public String get(String Url) throws ApiException {

        String finalUrl;
        if(Url.startsWith("https://") || Url.startsWith("http://")) {
            finalUrl = Url;
        }
        else{
            finalUrl = baseUrl + Url;
        }
        return request(finalUrl);

    }

    /**
     * Sends a GET request to the specified full URL and returns the response as a String.
     * @param fullUrl the full URL to send the GET request to
     * @throws ApiException if the request fails or the response code is not 200 (OK)
     * @return the response from the API server as a String
    */
    private String request(String fullUrl) throws ApiException {
        StringBuilder sb = new StringBuilder();

        try{
            URL url = new URL(fullUrl);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");

            if(token != null && !token.isEmpty()){
                connection.setRequestProperty("Authorization", token);
            }

            int responseCode = connection.getResponseCode();

            if(responseCode != 200){
                throw new ApiException(TypeErrorResponse(responseCode));
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));

            String line;

            while((line = in.readLine()) != null) {
                sb.append(line);
                sb.append("\n");
            }

            in.close();
            connection.disconnect();

            return sb.toString();

        }catch(IOException e) {
            throw new ApiException("Could not connect to API: " + e.getMessage());
        }
    }

    /**
     * Returns a descriptive error message based on the HTTP response code.
     * @param responseCode the HTTP response code from the API server
     * @return a descriptive error message corresponding to the response code
    */
    private String TypeErrorResponse(int responseCode){
        if(responseCode == 401) {
            return "Unauthorized: token is invalid or missing - " + responseCode ;
        }else if(responseCode == 403) {
            return "Forbidden: not having permission to access this resource";
        }else if(responseCode == 404) {
            return "Not found: the endpoint doesnt exist";
        }else if(responseCode == 500){
            return "Server error: the API server has a problem";
        }else {
            return "API request failed with response code: " + responseCode;
        }
    }
}