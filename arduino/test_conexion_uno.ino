#include <Wire.h>

const byte MPU_ADDR_1 = 0x68;
const byte MPU_ADDR_2 = 0x69;
const int BUTTON_PIN = 8;
const int POT_PIN = A0;
const int LED_PIN = LED_BUILTIN;

byte mpuAddr = 0;
bool mpuOk = false;
unsigned long lastRetryMs = 0;

void setup() {
  Serial.begin(9600);
  delay(500);

  Serial.println("==== TEST CONEXIONES UNO ====");
  Serial.println("Monitor Serie: 9600 baudios");
  Serial.println("MPU SDA=A4 SCL=A5 | Pulsador D8 | Pot A0");

  pinMode(BUTTON_PIN, INPUT_PULLUP);
  pinMode(LED_PIN, OUTPUT);

  Wire.begin();

#if defined(WIRE_HAS_TIMEOUT)
  Wire.setWireTimeout(3000, true);
#endif

  mpuAddr = detectMPUAddress();
  if (mpuAddr != 0) {
    mpuOk = initMPU(mpuAddr);
  }

  if (mpuOk) {
    Serial.print("MPU-6050: OK en direccion 0x");
    Serial.println(mpuAddr, HEX);
  } else {
    Serial.println("MPU-6050: NO DETECTADO");
    scanI2CBus();
  }

  Serial.println("--------------------------------");
}

void loop() {
  int buttonPressed = (digitalRead(BUTTON_PIN) == LOW) ? 1 : 0;
  int potValue = analogRead(POT_PIN);

  int16_t rawAx = 0;
  int16_t rawAy = 0;
  int16_t rawAz = 0;

  float ax = 0.0;
  float ay = 0.0;
  float az = 0.0;

  if (!mpuOk && millis() - lastRetryMs >= 2000) {
    lastRetryMs = millis();
    mpuAddr = detectMPUAddress();
    if (mpuAddr != 0 && initMPU(mpuAddr)) {
      mpuOk = true;
      Serial.print("MPU reconectado en 0x");
      Serial.println(mpuAddr, HEX);
    }
  }

  if (mpuOk) {
    readAccel(mpuAddr, rawAx, rawAy, rawAz);
    ax = rawAx / 16384.0;
    ay = rawAy / 16384.0;
    az = rawAz / 16384.0;
  }

  // LED interno encendido cuando el pulsador esta presionado.
  digitalWrite(LED_PIN, buttonPressed == 1 ? HIGH : LOW);

  Serial.print("AX: ");
  Serial.print(ax, 2);
  Serial.print(" | AY: ");
  Serial.print(ay, 2);
  Serial.print(" | AZ: ");
  Serial.print(az, 2);
  Serial.print(" | BTN: ");
  Serial.print(buttonPressed);
  Serial.print(" | POT: ");
  Serial.print(potValue);
  Serial.print(" | MPU: ");
  Serial.println(mpuOk ? "OK" : "NO");

  delay(300);
}

byte detectMPUAddress() {
  if (isDevicePresent(MPU_ADDR_1)) {
    return MPU_ADDR_1;
  }
  if (isDevicePresent(MPU_ADDR_2)) {
    return MPU_ADDR_2;
  }
  return 0;
}

bool isDevicePresent(byte addr) {
  Wire.beginTransmission(addr);
  return Wire.endTransmission(true) == 0;
}

void scanI2CBus() {
  bool foundAny = false;
  Serial.println("Escaneo I2C (1..126):");

  for (byte addr = 1; addr < 127; addr++) {
    Wire.beginTransmission(addr);
    byte error = Wire.endTransmission(true);
    if (error == 0) {
      foundAny = true;
      Serial.print("- Dispositivo en 0x");
      if (addr < 16) {
        Serial.print("0");
      }
      Serial.println(addr, HEX);
    }
  }

  if (!foundAny) {
    Serial.println("- No se encontro ningun dispositivo I2C");
  }
}

bool initMPU(byte addr) {
  byte who = readRegister8(addr, 0x75);

  if (who != 0x68 && who != 0x69) {
    return false;
  }

  Wire.beginTransmission(addr);
  Wire.write(0x6B);
  Wire.write(0x00);

  return Wire.endTransmission(true) == 0;
}

byte readRegister8(byte addr, byte reg) {
  Wire.beginTransmission(addr);
  Wire.write(reg);

  if (Wire.endTransmission(false) != 0) {
    return 0;
  }

  Wire.requestFrom(addr, (byte)1, (byte)true);
  if (Wire.available()) {
    return Wire.read();
  }

  return 0;
}

void readAccel(byte addr, int16_t &ax, int16_t &ay, int16_t &az) {
  Wire.beginTransmission(addr);
  Wire.write(0x3B);

  if (Wire.endTransmission(false) != 0) {
    ax = 0;
    ay = 0;
    az = 0;
    return;
  }

  Wire.requestFrom(addr, (byte)6, (byte)true);

  if (Wire.available() >= 6) {
    ax = (Wire.read() << 8) | Wire.read();
    ay = (Wire.read() << 8) | Wire.read();
    az = (Wire.read() << 8) | Wire.read();
  } else {
    ax = 0;
    ay = 0;
    az = 0;
  }
}
