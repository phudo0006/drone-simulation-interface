package com.team1.gui;

import com.team1.api.ApiException;
import com.team1.model.ReportData;
import com.team1.service.ReportExporter;
import com.team1.service.ReportFormatter;
import com.team1.service.ReportService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingWorker;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * User can generate and display drone simulation reports as well as export the report to a text file.
 * @author Duc Thien Nguyen, Minh Phu Do
 */


public class ReportPanel extends JPanel {

    private static final Logger LOGGER = Logger.getLogger(ReportPanel.class.getName());

    private final JTextArea reportArea;

    private final ReportService reportService;
    private final ReportFormatter reportFormatter;
    private final ReportExporter reportExporter;

    private final JButton generateButton;
    private final JButton exportButton;


    /**
     * Constructs a ReportPanel with the specified ReportService.
     * @param reportService the ReportService used to generate the report data
     * @param reportExporter the exporter used to save report content
     */
    public ReportPanel(ReportService reportService, ReportExporter reportExporter) {

        this.reportService = reportService;
        this.reportFormatter = new ReportFormatter();
        this.reportExporter = reportExporter;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        setBackground(new Color(224, 236, 255));
        
        JLabel titleLabel = new JLabel("DRONE SIMULATION REPORT", JLabel.CENTER);
        titleLabel.setFont(new Font("Times New Roman",Font.BOLD,24));
        
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        generateButton = new JButton("Generate Report");
        exportButton = new JButton("Export File");
        reportArea.setWrapStyleWord(true);
        reportArea.setLineWrap(false);
        reportArea.setBackground(new Color(245,245,220));
        reportArea.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255,215,0), 4),
                        BorderFactory.createEmptyBorder(20,20,20,20)
                )
        );

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(null);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        generateButton.setFocusPainted(false);
        exportButton.setFocusPainted(false);

        generateButton.addActionListener(e -> generateReport());
        exportButton.addActionListener(e -> exportReport());

        buttonPanel.add(generateButton);
        buttonPanel.add(exportButton);

        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

    }

    /**Generates the drone simulation report.*/
    private void generateReport() {
            generateButton.setEnabled(false);
            exportButton.setEnabled(false);

            reportArea.setText("Generating report...");

        LOGGER.info("Generating drone report ...");

        SwingWorker<ReportData, Void> worker = new SwingWorker<>() {

            @Override
            protected ReportData doInBackground() throws ApiException, IOException {
                return reportService.generateReportData();
            }

            @Override
            protected void done() {
                try {
                    ReportData data = get();
                    String report = reportFormatter.format(data);

                    reportArea.setText(report);

                    LOGGER.info("Drone report generated successfully");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();

                    LOGGER.log(Level.WARNING,"Report generation was interrupted",exception);

                    showGenerateError("Report generation was interrupted");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause.getMessage();

                    LOGGER.log(Level.SEVERE, "Failed to generate report", exception.getCause());

                    showGenerateError(message);
                } finally {
                    generateButton.setEnabled(true);
                    exportButton.setEnabled(true);
                }
            }
        };
        worker.execute();

    }

    /** Exports the report to a text file (drone-report.txt).*/
    private void exportReport() {
        String generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String reportText = reportArea.getText();
        LOGGER.info("Exporting drone report ... ");

        if (reportText.isBlank()) {
            LOGGER.warning("No report available to export. No report generated yet!");
            JOptionPane.showMessageDialog(
                    this,
                    "Please generate the report first.",
                    "No Report Available!",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("Export Drone Report");
        fileChooser.setSelectedFile(new java.io.File("drone-report.txt"));

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path filePath = fileChooser.getSelectedFile().toPath();

        try {
            reportExporter.export(filePath, reportText);

            LOGGER.info("Report exported successfully to: " + filePath);


            JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully.",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException exception) {
            LOGGER.log(Level.SEVERE, "Failed to export report.", exception);
            JOptionPane.showMessageDialog(
                    this,
                    "Could not export the report:\n" + exception.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    /**
     * Displays an error message dialog when report generation fails.
     * @param message The error message to display.
     */
    private void showGenerateError(String message) {
        reportArea.setText("");
        JOptionPane.showMessageDialog(
                this,
                "Could not generate the report:\n" + message,
                "Generate Report Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}