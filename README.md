# 🌤 SkyCast Weather — Android Weather App (Java)

SkyCast Weather is a modern Android weather application built using **Java in Android Studio**.
The app fetches real-time weather data from the OpenWeather API and displays it using a dynamic, responsive UI that adapts to weather conditions, time of day, and user location.

The project demonstrates real-world mobile development concepts including REST API integration, GPS location detection, offline caching, and dynamic UI rendering.

---

## ✨ Features

### 🌍 Location & Search

* Automatic weather detection using GPS location
* Manual city search (supports worldwide cities)
* Permission-based runtime location handling

### 📡 Real-Time Weather

* Live temperature
* Weather description
* Humidity
* Wind speed
* Feels-like temperature
* Weather icon from API

### 🎨 Dynamic UI

* Background theme changes based on weather condition
* Automatic **day/night mode** using sunrise & sunset timestamps
* Weather-specific visuals (sunny, cloudy, rainy, night)

### 🔄 Smart User Experience

* Pull-to-refresh gesture
* Loading spinner while fetching data
* Retry button on network failure
* Error handling for invalid city

### 💾 Offline Support

* Last fetched weather stored locally using SharedPreferences
* Weather appears instantly even without internet
* Updates automatically when connection returns

---

## 🧠 Concepts Implemented

This project demonstrates practical Android development skills:

* REST API consumption using **Retrofit**
* JSON parsing using **Gson**
* Image loading & caching using **Glide**
* GPS integration using **FusedLocationProviderClient**
* Runtime permissions (Location)
* Asynchronous network callbacks
* State-driven UI rendering
* SwipeRefreshLayout (pull-to-refresh)
* Local persistence (SharedPreferences caching)
* Error handling & retry mechanism

---

## 🛠 Tech Stack

| Technology                    | Usage                    |
| ----------------------------- | ------------------------ |
| Java                          | Core Android development |
| Android Studio                | IDE                      |
| Retrofit                      | API networking           |
| OkHttp                        | HTTP client logging      |
| Gson                          | JSON deserialization     |
| Glide                         | Weather icon loading     |
| Google Play Location Services | GPS location detection   |
| SharedPreferences             | Offline cache            |
| SwipeRefreshLayout            | Pull-to-refresh UI       |

---


## 🔑 API Used

Weather data is provided by:

**OpenWeatherMap API**
https://openweathermap.org/api

---

## 🚀 How to Run the Project

1. Clone the repository

   ```bash
   git clone https://github.com/yourusername/skycast-weather.git
   ```

2. Open in Android Studio

3. Create a free API key from OpenWeatherMap

4. Add your key inside:

   ```
   utils/Constants.java
   ```

   ```java
   public static final String API_KEY = "YOUR_API_KEY_HERE";
   ```

5. Build & Run on a real device (recommended for GPS)

---

## 📌 Permissions Required

* Internet
* Network state
* Fine location
* Coarse location

---

## 📚 Learning Outcome

This project was created as a practical implementation of Android application development, covering networking, location services, caching, UI state management, and user experience design.

---

## 👨‍💻 Author

**Divyesh Singh**

BCA Student | Android Developer | Java & Flutter Learner

---

## 📄 License

This project is for educational purposes and open for learning and improvement.
