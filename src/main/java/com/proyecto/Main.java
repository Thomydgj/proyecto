package com.proyecto;

import com.proyecto.model.SensorData;
import com.proyecto.serial.ArduinoSerialReader;
import com.proyecto.serial.FakeDataGenerator;
import com.proyecto.ui.DesktopDashboard;
import com.proyecto.web.LocalWebServer;

public class Main {

    public static void main(String[] args) {
        String portName = null;
        int baudRate = 9600;
        int webPort = 8080;

        for (String arg : args) {
            if (arg.startsWith("--port=")) {
                portName = arg.substring("--port=".length()).trim();
            } else if (arg.startsWith("--baud=")) {
                baudRate = parseIntOrDefault(arg.substring("--baud=".length()), 9600);
            } else if (arg.startsWith("--web-port=")) {
                webPort = parseIntOrDefault(arg.substring("--web-port=".length()), 8080);
            } else if ("--help".equals(arg)) {
                printHelp();
                return;
            }
        }

        SensorData sensorData = new SensorData();
        ArduinoSerialReader serialReader = new ArduinoSerialReader(sensorData, portName, baudRate);
        FakeDataGenerator fakeDataGenerator = new FakeDataGenerator(sensorData);

        boolean serialConnected = serialReader.start();
        String modeText;

        if (serialConnected) {
            modeText = "Arduino conectado en " + serialReader.getConnectedPortName();
        } else {
            modeText = "Modo simulacion activo (sin Arduino)";
            fakeDataGenerator.start();
            ArduinoSerialReader.printAvailablePorts();
            System.out.println("No se pudo abrir un puerto serie. Se usa simulacion.");
        }

        LocalWebServer webServer = new LocalWebServer(sensorData, webPort);
        webServer.start();

        DesktopDashboard dashboard = new DesktopDashboard(sensorData, modeText, webPort);
        dashboard.show();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            fakeDataGenerator.stop();
            serialReader.stop();
            webServer.stop();
        }));

        printStartTips(webPort);
    }

    private static int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static void printStartTips(int webPort) {
        System.out.println("--------------------------------------------");
        System.out.println("Dashboard Java iniciado");
        System.out.println("Web local: http://localhost:" + webPort);
        System.out.println("Para ayuda de argumentos: --help");
        System.out.println("--------------------------------------------");
    }

    private static void printHelp() {
        System.out.println("Uso:");
        System.out.println("mvn compile exec:java");
        System.out.println("mvn compile exec:java -Dexec.args=\"--port=COM3 --baud=9600 --web-port=8080\"");
        System.out.println("");
        System.out.println("Argumentos disponibles:");
        System.out.println("--port=<nombre_puerto>   Ejemplo: /dev/cu.usbmodem14101 o COM3");
        System.out.println("--baud=<baudios>         Ejemplo: 9600");
        System.out.println("--web-port=<puerto_web>  Ejemplo: 8080");
        System.out.println("--help                   Muestra esta ayuda");
    }
}
