
#include <WiFi.h>
#include <Firebase_ESP_Client.h>
#include <ESP32Servo.h>
#include <Arduino.h>


//Provide the token generation process info.
#include "addons/TokenHelper.h"c:\Users\Malik\Desktop\FYPs\Soil-Malaika & Sumera\ESP32\NPK\NPK.ino
//Provide the RTDB payload printing info and other helper functions.
#include "addons/RTDBHelper.h"


// Insert your network credentials
#define WIFI_SSID "Mr.Robot"
#define WIFI_PASSWORD "A2z+malik@"
// Firebase Configuration
#define API_KEY "AIzaSyCqOUsXWi4uyZjoSq8rhLxyb4V_bo2pVJg"
#define DATABASE_URL "https://spotmate-395108-default-rtdb.firebaseio.com" 

//Define Firebase Data object
FirebaseData fbdo;
FirebaseConfig config;
FirebaseAuth auth;



bool servoMoved[2] = {false, false}; // Assuming you have 2 parking slots

// Pins
#define SERVO_PIN 5
#define BUZZER_PIN 2
#define IR_SENSOR_1_PIN 13
#define IR_SENSOR_2_PIN 15
#define GREEN_LED_1_PIN 25
#define ORANGE_LED_1_PIN 26
#define GREEN_LED_2_PIN 27
#define ORANGE_LED_2_PIN 32

Servo servo;
 bool signupOK = false;

unsigned long servoStartTime = 0;
bool isServoMoving = false;


void setup() {
  Serial.begin(115200);

  // Pin Modes
  pinMode(BUZZER_PIN, OUTPUT);
  pinMode(IR_SENSOR_1_PIN, INPUT);
  pinMode(IR_SENSOR_2_PIN, INPUT);
  pinMode(GREEN_LED_1_PIN, OUTPUT);
  pinMode(ORANGE_LED_1_PIN, OUTPUT);
  pinMode(GREEN_LED_2_PIN, OUTPUT);
  pinMode(ORANGE_LED_2_PIN, OUTPUT);

  servo.attach(SERVO_PIN);
  servo.write(97); // Initial position

  // Connect to WiFi
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting to Wi-Fi");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print(".");
    delay(300);
  }
  Serial.println("Connected to WiFi with IP");
  Serial.println(WiFi.localIP());
  Serial.println();


/* Assign the api key (required) */
  config.api_key = API_KEY;

  /* Assign the RTDB URL (required) */
  config.database_url = DATABASE_URL;

  /* Sign up */
  if (Firebase.signUp(&config, &auth, "", "")) {
    Serial.println("ok");
    signupOK = true;
  }
  else {
    Serial.printf("%s\n", config.signer.signupError.message.c_str());
  }

  /* Assign the callback function for the long running token generation task */
  config.token_status_callback = tokenStatusCallback; //see addons/TokenHelper.h
  // auth.token.token = "LbgpgY06KjzznkG1ocQTYel72lhBKPdhOTh9gw61";

  Firebase.begin(&config, &auth);
  Firebase.reconnectWiFi(true);
}

void loop() {
  Serial.println("Start of loop iteration.");
   // Check WiFi connection status and attempt to reconnect if disconnected
    if (WiFi.status() != WL_CONNECTED) {
        Serial.println("Lost WiFi connection. Reconnecting...");
        WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
        while (WiFi.status() != WL_CONNECTED) {
            delay(500);
            Serial.print(".");
        }
        Serial.println("Reconnected.");
    }
     
    // Check Firebase connection and attempt to reconnect if disconnected
    if (!Firebase.ready()) {
        Serial.println("Lost connection to Firebase. Reconnecting...");
        Firebase.reconnectWiFi(true);
    }

  checkParkingSlot("-NgTpkvSUOJkf2mviwVM", IR_SENSOR_1_PIN, GREEN_LED_1_PIN, ORANGE_LED_1_PIN,0);
  checkParkingSlot("-NgTpkvSUOJkf2mviwVN", IR_SENSOR_2_PIN, GREEN_LED_2_PIN, ORANGE_LED_2_PIN,1);
   // Buzzer logic based on IR sensors
    if (digitalRead(IR_SENSOR_1_PIN) == HIGH || digitalRead(IR_SENSOR_2_PIN) == HIGH) {
        digitalWrite(BUZZER_PIN, HIGH);
    } else {
        digitalWrite(BUZZER_PIN, LOW);
    }
  delay(3000); 
  Serial.println("End of loop iteration");
}

void checkParkingSlot(String slotId, int irPin, int greenLedPin, int orangeLedPin, int slotIndex) {
    String basePath = "/ParkingSlots/-NdgWXEQhtDE2fqnRL3f/" + slotId;
    String statusPath = basePath + "/status";
    String scannedPath = basePath + "/scanned";
    String status="";
    String scanned="";
    if (Firebase.RTDB.getString(&fbdo, statusPath.c_str())) {
        status = fbdo.stringData();
        Serial.print("Status: ");
        Serial.println(status);
    }
    if (Firebase.RTDB.getString(&fbdo, scannedPath.c_str())) {
        scanned = fbdo.stringData();
        Serial.print("Scanned: ");
        Serial.println(scanned);
    }  
      if (status == "available") {
      digitalWrite(greenLedPin, LOW);
      digitalWrite(orangeLedPin, LOW);
      // Buzzer logic based on IR sensors
    // if (digitalRead(IR_SENSOR_1_PIN) == HIGH || digitalRead(IR_SENSOR_2_PIN) == HIGH) {
    //     digitalWrite(BUZZER_PIN, HIGH);
    // } else {
    //     digitalWrite(BUZZER_PIN, LOW);
    // }
      } 
      else if (status == "booked" && scanned == "no") {
        digitalWrite(orangeLedPin, HIGH);
        digitalWrite(greenLedPin, LOW);
        servoMoved[slotIndex] = false; 
        // if (digitalRead(irPin) == LOW) { // Assuming active low IR sensor
        //   digitalWrite(BUZZER_PIN, HIGH);
        // } else {
        //   digitalWrite(BUZZER_PIN, LOW);
        // }
     } 
    else if (status == "booked" && scanned == "yes") {
      digitalWrite(orangeLedPin, LOW);
      digitalWrite(greenLedPin, HIGH);
      // digitalWrite(BUZZER_PIN, LOW);

        if (!servoMoved[slotIndex] && !isServoMoving) {
          servo.write(5);
          servoStartTime = millis(); // Record the start time
          isServoMoving = true;
      } 

      if (isServoMoving && (millis() - servoStartTime > 4000)) {
          servo.write(97); // Reset position after 4 seconds
          servoMoved[slotIndex] = true; 
          isServoMoving = false;
      }

      // Check for car presence
      if (digitalRead(irPin) == LOW) { // Assuming active low IR sensor
        digitalWrite(greenLedPin, LOW);
      }
    }
  }

