package com.team1;

import javax.swing.SwingUtilities;

import com.team1.gui.MainFrame;

public class MainTest {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });

    }
}