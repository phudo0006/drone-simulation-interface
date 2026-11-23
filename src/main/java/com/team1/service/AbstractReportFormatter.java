package com.team1.service;

import com.team1.model.ReportData;

/**
 * Defines the base behavior for formatting report data.
 * @author Minh Phu Do
 */
public abstract class AbstractReportFormatter {
     /**
      * Formats the provided report data.
      * 
      * @param data the report data to format
      * @return the formatted report
     */
    public abstract String format(ReportData data);
}
