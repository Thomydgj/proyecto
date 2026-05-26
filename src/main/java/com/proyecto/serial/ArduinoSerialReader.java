package com.proyecto.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.proyecto.model.SensorData;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;

public class ArduinoSerialReader {

    private final SensorData sensorData;
    private final String requestedPort;
    private final int baudRate;

    private volatile boolean running;
    private Thread worker;
    private SerialPort serialPort;

    public ArduinoSerialReader(SensorData sensorData, String requestedPort, int baudRate) {
        this.sensorData = sensorData;
        this.requestedPort = requestedPort;
        this.baudRate = baudRate;
    }

    public boolean start() {
        SerialPort port = choosePort();
        if (port == null) {
            return false;
        }

        port.setComPortParameters(baudRate, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
        // Espera bloqueante hasta que llegue una linea completa desde Arduino.
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 0, 0);

        if (!port.openPort()) {
            return false;
        }

        this.serialPort = port;
        this.running = true;

        this.worker = new Thread(this::readLoop, "arduino-serial-reader");
        this.worker.setDaemon(true);
        this.worker.start();

        System.out.println("Puerto serie abierto: " + port.getSystemPortName());
        return true;
    }

    private void readLoop() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(serialPort.getInputStream()))) {
            String line;
            while (running && (line = reader.readLine()) != null) {
                parseLine(line.trim());
            }
        } catch (Exception e) {
            if (running) {
                System.out.println("Error leyendo serie: " + e.getMessage());
            }
        } finally {
            stop();
        }
    }

    private void parseLine(String line) {
        if (line.isEmpty()) {
            return;
        }

        String[] parts = line.split(",");
        if (parts.length < 5) {
            return;
        }

        try {
            double ax = Double.parseDouble(parts[0].trim());
            double ay = Double.parseDouble(parts[1].trim());
            double az = Double.parseDouble(parts[2].trim());
            boolean buttonPressed = parseButton(parts[3].trim());
            int potentiometer = Integer.parseInt(parts[4].trim());

            sensorData.update(ax, ay, az, buttonPressed, potentiometer);
        } catch (NumberFormatException ignored) {
            // Ignorar lineas mal formateadas para mantener el ejemplo sencillo.
        }
    }

    private boolean parseButton(String value) {
        String normalized = value.toLowerCase(Locale.US);
        return "1".equals(normalized) || "true".equals(normalized) || "on".equals(normalized);
    }

    private SerialPort choosePort() {
        SerialPort[] ports = SerialPort.getCommPorts();
        if (ports.length == 0) {
            return null;
        }

        if (requestedPort != null && !requestedPort.isBlank()) {
            String wanted = requestedPort.trim().toLowerCase(Locale.US);
            for (SerialPort port : ports) {
                String sys = port.getSystemPortName().toLowerCase(Locale.US);
                String desc = port.getDescriptivePortName().toLowerCase(Locale.US);
                if (sys.equals(wanted) || desc.contains(wanted)) {
                    return port;
                }
            }
            return null;
        }

        for (SerialPort port : ports) {
            String text = (port.getSystemPortName() + " " + port.getDescriptivePortName()).toLowerCase(Locale.US);
            if (looksLikeArduinoPort(text)) {
                return port;
            }
        }

        for (SerialPort port : ports) {
            String text = (port.getSystemPortName() + " " + port.getDescriptivePortName()).toLowerCase(Locale.US);
            if (!looksLikeVirtualPort(text)) {
                return port;
            }
        }

        return null;
    }

    private boolean looksLikeArduinoPort(String text) {
        return text.contains("usb")
                || text.contains("arduino")
                || text.contains("ch340")
                || text.contains("cp210")
                || text.contains("acm")
                || text.contains("modem");
    }

    private boolean looksLikeVirtualPort(String text) {
        return text.contains("debug")
                || text.contains("console")
                || text.contains("bluetooth");
    }

    public void stop() {
        running = false;

        if (serialPort != null && serialPort.isOpen()) {
            serialPort.closePort();
        }
    }

    public String getConnectedPortName() {
        if (serialPort == null) {
            return "";
        }
        return serialPort.getSystemPortName();
    }

    public static void printAvailablePorts() {
        SerialPort[] ports = SerialPort.getCommPorts();
        if (ports.length == 0) {
            System.out.println("No hay puertos serie disponibles.");
            return;
        }

        System.out.println("Puertos detectados:");
        for (SerialPort port : ports) {
            System.out.println("- " + port.getSystemPortName() + " | " + port.getDescriptivePortName());
        }
    }
}
