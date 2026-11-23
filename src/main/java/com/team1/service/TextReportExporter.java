package com.team1.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Exports report content to a text file.
 * @author Minh phu Do
 */
public class TextReportExporter implements ReportExporter{

    /**
     * Writes the report content to the specified text file.
     *
     * @param path the destination file path
     * @param content the report content
     * @throws IOException if the file cannot be written
     */
    @Override
    public void export(Path path, String content) throws IOException {

        Files.writeString(path, content, StandardCharsets.UTF_8);

    }
}
