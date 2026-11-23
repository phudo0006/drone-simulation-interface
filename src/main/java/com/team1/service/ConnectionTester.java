
package com.team1.service;

import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingWorker;

import com.team1.api.ApiClient;
import com.team1.api.ApiException;
import com.team1.config.SettingConfig;

/**
 * Tests the connection to the Drone API.
 * @author  Duc Thien Nguyen
 */
public class ConnectionTester {
    private static final Logger LOGGER = Logger.getLogger(ConnectionTester.class.getName());

    /** Interface for receiving the result of the connection test.*/
    public interface ConnectionListener {
        void onTesting();
        void onSuccess(String response);
        void onFailure(String message);
    }

/**
     * Tests the API connection in the background.
     *
     * @param url      API server URL
     * @param token    security token
     * @param listener receives the connection result
     */
    public void test(String url, String token, ConnectionListener listener) {        
        LOGGER.log(Level.INFO, "Start testing connection to API at " + url + " ... " );
        
        listener.onTesting();

        SwingWorker<String, Void> worker =new SwingWorker<String, Void>() {

            @Override 
            protected String doInBackground() throws ApiException {
                SettingConfig testConfig = new SettingConfig();

                testConfig.setBaseUrl(url);
                testConfig.setToken(token);

                ApiClient client = new ApiClient(testConfig);
                DroneService service = new DroneService(client);

                return service.testAPIConnection();
            }

            @Override 
            protected void done() {
                try {
                    String response = get();
                    LOGGER.log(Level.INFO, "Connection test successful: " + response);
                    listener.onSuccess(response);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    LOGGER.log(Level.WARNING, "Connection test was interrupted.", e);
                    listener.onFailure("Connection test was interrupted.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    LOGGER.log(Level.WARNING, "Connection test failed: \n\t " + cause);

                    String message = getErrorMessage(e);
                    listener.onFailure(message);
                }
            }
        };

        worker.execute();
    }

/**
     * Gets a readable error message.
     *
     * @param exception exception produced during the connection test
     * @return readable error message
     */
    private String getErrorMessage(Exception exception) {
        Throwable cause = exception.getCause();

        if (cause != null && cause.getMessage() != null) {
            return cause.getMessage();
        }

        if (exception.getMessage() != null) {
            return exception.getMessage();
        }

        return "An unknown error occurred during the connection test.";
    }
}

