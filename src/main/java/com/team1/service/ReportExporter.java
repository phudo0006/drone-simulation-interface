package com.team1.service;

import java.io.IOException;
import java.nio.file.Path;
/**
 * Defines the behavior for exporting report content.
 * @author Minh Phu DO
 */
public interface ReportExporter {
    
    /**
     * Exports report content to the specified file.
     *
     * @param path the destination file path
     * @param content the report content
     * @throws IOException if the report cannot be written
     */    
    void export(Path path, String content) throws IOException;
}
