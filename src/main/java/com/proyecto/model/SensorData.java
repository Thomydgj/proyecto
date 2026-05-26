package com.proyecto.model;

import java.util.Locale;

public class SensorData {

    private double ax;
    private double ay;
    private double az;
    private boolean buttonPressed;
    private int potentiometer;
    private long timestamp;

    public SensorData() {
        update(0.0, 0.0, 0.0, false, 0);
    }

    public synchronized void update(double ax, double ay, double az, boolean buttonPressed, int potentiometer) {
        this.ax = ax;
        this.ay = ay;
        this.az = az;
        this.buttonPressed = buttonPressed;

        int fixedPot = potentiometer;
        if (fixedPot < 0) {
            fixedPot = 0;
        }
        if (fixedPot > 1023) {
            fixedPot = 1023;
        }
        this.potentiometer = fixedPot;

        this.timestamp = System.currentTimeMillis();
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(ax, ay, az, buttonPressed, potentiometer, timestamp);
    }

    public synchronized String toJson() {
        return "{"
                + "\"ax\":" + formatDouble(ax) + ","
                + "\"ay\":" + formatDouble(ay) + ","
                + "\"az\":" + formatDouble(az) + ","
                + "\"button\":" + buttonPressed + ","
                + "\"pot\":" + potentiometer + ","
                + "\"timestamp\":" + timestamp
                + "}";
    }

    private String formatDouble(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    public static class Snapshot {
        public final double ax;
        public final double ay;
        public final double az;
        public final boolean buttonPressed;
        public final int potentiometer;
        public final long timestamp;

        public Snapshot(double ax, double ay, double az, boolean buttonPressed, int potentiometer, long timestamp) {
            this.ax = ax;
            this.ay = ay;
            this.az = az;
            this.buttonPressed = buttonPressed;
            this.potentiometer = potentiometer;
            this.timestamp = timestamp;
        }
    }
}
