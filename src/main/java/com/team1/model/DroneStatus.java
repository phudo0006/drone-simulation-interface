package com.team1.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum DroneStatus {
    ON,
    OFF;

    @JsonCreator
    public static DroneStatus fromString(String value) {
        if ("OF".equals(value)) {
            return OFF;
        }

        return valueOf(value);
    }
}