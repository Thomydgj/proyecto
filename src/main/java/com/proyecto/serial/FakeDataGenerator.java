package com.proyecto.serial;

import com.proyecto.model.SensorData;

public class FakeDataGenerator {

    private final SensorData sensorData;

    private volatile boolean running;
    private Thread worker;

    public FakeDataGenerator(SensorData sensorData) {
        this.sensorData = sensorData;
    }

    public void start() {
        if (running) {
            return;
        }

        running = true;
        worker = new Thread(this::loop, "fake-data-generator");
        worker.setDaemon(true);
        worker.start();
    }

    private void loop() {
        long startTime = System.currentTimeMillis();
        int pot = 0;
        int direction = 25;
        boolean button = false;
        int ticks = 0;

        while (running) {
            double t = (System.currentTimeMillis() - startTime) / 1000.0;

            double ax = Math.sin(t) * 2.2;
            double ay = Math.cos(t * 0.7) * 1.8;
            double az = 9.8 + Math.sin(t * 0.5) * 0.4;

            if (ticks % 10 == 0) {
                button = !button;
            }

            pot += direction;
            if (pot >= 1023) {
                pot = 1023;
                direction = -25;
            }
            if (pot <= 0) {
                pot = 0;
                direction = 25;
            }

            sensorData.update(ax, ay, az, button, pot);
            ticks++;

            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop() {
        running = false;
        if (worker != null) {
            worker.interrupt();
        }
    }
}
