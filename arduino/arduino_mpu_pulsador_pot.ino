#include <Wire.h>

const int MPU_ADDR = 0x68;
const int BUTTON_PIN = 8;
const int POT_PIN = A0;

void setup() {
  Serial.begin(9600);
  Wire.begin();

  pinMode(BUTTON_PIN, INPUT_PULLUP);

  // Sacar al MPU-6050 del modo sleep.
  Wire.beginTransmission(MPU_ADDR);
  Wire.write(0x6B);
  Wire.write(0);
  Wire.endTransmission(true);

  delay(1000);
}

void loop() {
  int16_t rawAx;
  int16_t rawAy;
  int16_t rawAz;

  readAccel(rawAx, rawAy, rawAz);

  float ax = rawAx / 16384.0;
  float ay = rawAy / 16384.0;
  float az = rawAz / 16384.0;

  int buttonPressed = (digitalRead(BUTTON_PIN) == LOW) ? 1 : 0;
  int potValue = analogRead(POT_PIN);

  // Formato esperado por Java: ax,ay,az,button,pot
  Serial.print(ax, 2);
  Serial.print(",");
  Serial.print(ay, 2);
  Serial.print(",");
  Serial.print(az, 2);
  Serial.print(",");
  Serial.print(buttonPressed);
  Serial.print(",");
  Serial.println(potValue);

  delay(100);
}

void readAccel(int16_t &ax, int16_t &ay, int16_t &az) {
  Wire.beginTransmission(MPU_ADDR);
  Wire.write(0x3B);
  Wire.endTransmission(false);

  Wire.requestFrom(MPU_ADDR, 6, true);

  ax = (Wire.read() << 8) | Wire.read();
  ay = (Wire.read() << 8) | Wire.read();
  az = (Wire.read() << 8) | Wire.read();
}
