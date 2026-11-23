package com.team1;

import javax.swing.SwingUtilities;

import com.team1.gui.MainFrame;

import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger(Main.class.getName());
        logger.info("Starting Drone Simulation Interface ...");
      	SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            logger.info("Drone Simulation Interface started.");
        });
    }

}