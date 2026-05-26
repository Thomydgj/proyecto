# Proyecto: Dashboard Java + Web para Arduino

Este proyecto muestra en tiempo real:
- Datos del acelerometro MPU-6050 (X, Y, Z)
- Estado de un pulsador (cambio de color)
- Scroll horizontal segun valor de potenciometro

Tiene dos clientes al mismo tiempo:
- Interfaz Java Swing (escritorio)
- Cliente web (navegador)

Si no hay Arduino conectado, entra en modo simulacion automaticamente para que puedas avanzar sin hardware.

## 1) Requisitos

- Java 17 o superior
- Maven (opcional, solo si quieres usar flujo Maven)
- Arduino IDE (para cargar el sketch luego)

## 2) Ejecutar ahora mismo sin Arduino (recomendado, sin Maven)

```bash
./run-local.sh
```

Este script hace todo en un solo paso:
- Descarga la libreria serie (solo la primera vez)
- Compila
- Ejecuta

Se abre:
- Ventana Java Swing
- Servidor web local (por defecto en http://localhost:8080)

Si el puerto 8080 esta ocupado:

```bash
./run-local.sh --web-port=8081
```

## 3) Ejecutar con Maven (opcional)

```bash
mvn compile exec:java
```

## 4) Ejecutar con Arduino conectado (cuando lo tengas)

Primero sube el sketch de [arduino/arduino_mpu_pulsador_pot.ino](arduino/arduino_mpu_pulsador_pot.ino).

Luego ejecuta (sin Maven):

```bash
./run-local.sh --port=/dev/cu.usbmodemXXXX --baud=9600 --web-port=8080
```

O con Maven:

```bash
mvn compile exec:java -Dexec.args="--port=/dev/cu.usbmodemXXXX --baud=9600 --web-port=8080"
```

En macOS, algunos puertos tipicos son:
- /dev/cu.usbmodem14101
- /dev/cu.usbserial-xxxxx

Si no pasas `--port`, el programa intenta usar el primer puerto disponible.

## 5) Cableado rapido (Arduino UNO/Nano clasico)

### MPU-6050
- VCC -> 5V (o 3.3V segun tu modulo)
- GND -> GND
- SDA -> A4 (UNO)
- SCL -> A5 (UNO)

### Pulsador
- Un pin del pulsador -> D8
- Otro pin del pulsador -> GND

Nota: el sketch usa `INPUT_PULLUP`, por eso no necesitas resistencia externa en este ejemplo.

### Potenciometro (10k recomendado)
- Extremo 1 -> 5V
- Extremo 2 -> GND
- Pin central -> A0

## 6) Formato de datos serie esperado

Cada linea debe salir asi:

```text
ax,ay,az,button,pot
```

Ejemplo:

```text
0.12,-0.98,9.76,1,734
```

## 7) Verlo "en linea" (cliente remoto)

Como el servidor corre local, puedes exponerlo con un tunel.

### Opcion simple con ngrok

1. Instala ngrok
2. Ejecuta:

```bash
ngrok http 8080
```

3. ngrok te da una URL publica (https://...)
4. Comparte esa URL y veran el cliente web con datos en vivo

## 8) Parametros disponibles

- `--port=<puerto_serie>`
- `--baud=<baudios>`
- `--web-port=<puerto_http>`
- `--help`

## 9) Estructura basica

- `src/main/java/com/proyecto/Main.java`: arranque de app
- `src/main/java/com/proyecto/serial/ArduinoSerialReader.java`: lectura serie real
- `src/main/java/com/proyecto/serial/FakeDataGenerator.java`: simulacion sin hardware
- `src/main/java/com/proyecto/ui/DesktopDashboard.java`: interfaz Java Swing
- `src/main/java/com/proyecto/web/LocalWebServer.java`: servidor HTTP + API
- `src/main/resources/web/`: cliente web
- `arduino/arduino_mpu_pulsador_pot.ino`: sketch Arduino

## 10) Sketch rapido para probar conexiones en Arduino IDE

Si primero quieres validar hardware sin Java, usa:

- `arduino/test_conexion_uno.ino`

Pasos:

1. Abre `arduino/test_conexion_uno.ino` en Arduino IDE.
2. Selecciona placa Arduino UNO y el puerto correcto.
3. Sube el sketch.
4. Abre Monitor Serie a 9600 baudios.

Que debes ver:

- `MPU-6050: OK` si el sensor esta bien cableado.
- Lineas continuas con `AX`, `AY`, `AZ`, `BTN`, `POT`.
- `BTN` cambia entre 0/1 al pulsar el boton.
- `POT` cambia entre ~0 y ~1023 al girar el potenciometro.

Nota:

- En este proyecto el pulsador esta en `D8` para no usar pines digitales 0 a 7.
- Si ves caracteres raros en el Monitor Serie: revisa que el baud sea 9600 y que el puerto elegido sea el del Arduino (normalmente `/dev/cu.usbmodem...` o `/dev/cu.usbserial...`, no `debug-console`).
