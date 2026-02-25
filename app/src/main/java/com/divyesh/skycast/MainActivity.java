package com.divyesh.skycast;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.divyesh.skycast.network.ApiClient;
import com.divyesh.skycast.network.ApiInterface;
import com.divyesh.skycast.utils.Constants;
import com.divyesh.skycast.models.WeatherResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.content.Intent;
import android.widget.ImageButton;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.Button;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.divyesh.skycast.utils.WeatherCache;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import android.content.SharedPreferences;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "WEATHER_DEBUG";
    private static final int SEARCH_REQUEST = 101;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_CODE = 100;
    TextView tvCity, tvTemp, tvDesc, tvFeels, tvHumidity, tvWind;
    ConstraintLayout mainLayout;
    ImageView imgWeather;
    ImageButton btnOpenSearch;
    ProgressBar progressBar;
    Button btnRetry;
    SwipeRefreshLayout swipeRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        tvCity = findViewById(R.id.tvCity);
        tvTemp = findViewById(R.id.tvTemp);
        tvDesc = findViewById(R.id.tvDesc);
        tvFeels = findViewById(R.id.tvFeels);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvWind = findViewById(R.id.tvWind);
        mainLayout = findViewById(R.id.mainLayout);
        imgWeather = findViewById(R.id.imgWeather);
        btnOpenSearch = findViewById(R.id.btnOpenSearch);
        progressBar = findViewById(R.id.progressBar);
        btnRetry = findViewById(R.id.btnRetry);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        btnRetry.setOnClickListener(v -> fetchWeather());

        loadCachedWeather();
        checkLocationPermission();

        swipeRefresh.setOnRefreshListener(() -> {

            if (fusedLocationClient != null) {
                getCurrentLocation();
            } else {
                fetchWeather();
            }

        });

        btnOpenSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivityForResult(intent, SEARCH_REQUEST);
        });
    }
    private void loadCachedWeather() {

        SharedPreferences pref = WeatherCache.getWeather(this);

        if (!pref.contains("city")) return;

        String city = pref.getString("city", "");
        float temp = pref.getFloat("temp", 0);
        float feels = pref.getFloat("feels", 0);
        int humidity = pref.getInt("humidity", 0);
        float wind = pref.getFloat("wind", 0);
        String desc = pref.getString("desc", "");
        String icon = pref.getString("icon", "");
        String condition = pref.getString("condition", "");
        boolean isNight = pref.getBoolean("isnight", false);

        tvCity.setText(city);
        tvTemp.setText(Math.round(temp) + "°C");
        tvDesc.setText(desc);
        tvFeels.setText("Feels like " + Math.round(feels) + "°C");
        tvHumidity.setText("Humidity " + humidity + "%");
        tvWind.setText("Wind " + wind + " km/h");

        String iconUrl = "https://openweathermap.org/img/wn/" + icon + "@4x.png";
        Glide.with(this).load(iconUrl).into(imgWeather);

        // background
        if (isNight) {
            mainLayout.setBackgroundResource(R.drawable.bg_night);
        } else {
            mainLayout.setBackgroundResource(R.drawable.bg_sunny);
        }
    }
    private void checkLocationPermission() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);

        } else {
            getCurrentLocation();
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                fetchWeather(); // fallback to default city
            }
        }
    }
    private void getCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {

            if (location != null) {

                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                fetchWeatherByCoordinates(latitude, longitude);

            } else {
                fetchWeather(); // fallback
            }
        });
    }
    private void fetchWeatherByCoordinates(double latitude, double longitude) {

        progressBar.setVisibility(View.VISIBLE);


        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

        Call<WeatherResponse> call = apiInterface.getCurrentWeather(
                latitude,
                longitude,
                Constants.API_KEY,
                "metric"
        );

        call.enqueue(new Callback<WeatherResponse>() {

            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {

                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {

                    WeatherResponse data = response.body();
                    String city = data.name;
                    double temperature = data.main.temp;
                    double feelsLike = data.main.feels_like;
                    int humidity = data.main.humidity;
                    String description = data.weather.get(0).description;
                    double windSpeed = data.wind.speed;
                    String condition = data.weather.get(0).main;
                    String iconCode = data.weather.get(0).icon;
                    long sunrise = data.sys.sunrise;
                    long sunset = data.sys.sunset;
                    long currentTime = data.dt;

                    boolean isNight = currentTime < sunrise || currentTime > sunset;

                   // String condition = data.weather.get(0).main;


                    // TEXT
                    tvCity.setText(data.name);
                    tvTemp.setText(Math.round(data.main.temp) + "°C");
                    tvDesc.setText(data.weather.get(0).description);
                    tvFeels.setText("Feels like " + Math.round(data.main.feels_like) + "°C");
                    tvHumidity.setText("Humidity " + data.main.humidity + "%");
                    tvWind.setText("Wind " + data.wind.speed + " km/h");
                    WeatherCache.saveWeather(
                            MainActivity.this,
                            city,
                            temperature,
                            feelsLike,
                            humidity,
                            windSpeed,
                            description,
                            iconCode,
                            condition,
                            isNight
                    );

                    // ICON
                    //String iconCode = data.weather.get(0).icon;
                    String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@4x.png";

                    Glide.with(MainActivity.this)
                            .load(iconUrl)
                            .into(imgWeather);

                    // BACKGROUND
                    if (isNight) {

                        switch (condition) {

                            case "Clear":
                                mainLayout.setBackgroundResource(R.drawable.bg_night);
                                break;

                            case "Clouds":
                                mainLayout.setBackgroundResource(R.drawable.bg_cloudy_night);
                                break;

                            case "Rain":
                            case "Drizzle":
                            case "Thunderstorm":
                                mainLayout.setBackgroundResource(R.drawable.bg_rain_night);
                                break;

                            default:
                                mainLayout.setBackgroundResource(R.drawable.bg_night);
                                break;
                        }

                    } else {

                        switch (condition) {

                            case "Clear":
                                mainLayout.setBackgroundResource(R.drawable.bg_sunny);
                                break;

                            case "Clouds":
                                mainLayout.setBackgroundResource(R.drawable.bg_cloudy);
                                break;

                            case "Rain":
                            case "Drizzle":
                            case "Thunderstorm":
                                mainLayout.setBackgroundResource(R.drawable.bg_rain);
                                break;

                            default:
                                mainLayout.setBackgroundResource(R.drawable.bg_sunny);
                                break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {

                progressBar.setVisibility(View.GONE);
                btnRetry.setVisibility(View.VISIBLE);
                swipeRefresh.setRefreshing(false);

                Toast.makeText(MainActivity.this,
                        "Location weather failed",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void fetchWeather() {
        progressBar.setVisibility(View.VISIBLE);

        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

        // Ahmedabad coordinates
        double latitude = 23.0225;
        double longitude = 72.5714;

        Call<WeatherResponse> call = apiInterface.getCurrentWeather(
                latitude,
                longitude,
                Constants.API_KEY,
                "metric"
        );

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    WeatherResponse data = response.body();
                    long sunrise = data.sys.sunrise;
                    long sunset = data.sys.sunset;
                    long currentTime = data.dt;
                    String city = data.name;
                    double temperature = data.main.temp;
                    double feelsLike = data.main.feels_like;
                    int humidity = data.main.humidity;
                    String description = data.weather.get(0).description;
                    double windSpeed = data.wind.speed;
                    String condition = data.weather.get(0).main;
                    String iconCode = data.weather.get(0).icon;
                    boolean isNight = currentTime < sunrise || currentTime > sunset;
                    String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@4x.png";

                    Glide.with(MainActivity.this)
                            .load(iconUrl)
                            .into(imgWeather);
                    if (isNight) {

                        switch (condition) {

                            case "Clear":
                                mainLayout.setBackgroundResource(R.drawable.bg_night);
                                break;

                            case "Clouds":
                                mainLayout.setBackgroundResource(R.drawable.bg_cloudy_night);
                                break;

                            case "Rain":
                            case "Drizzle":
                            case "Thunderstorm":
                                mainLayout.setBackgroundResource(R.drawable.bg_rain_night);
                                break;

                            default:
                                mainLayout.setBackgroundResource(R.drawable.bg_night);
                                break;
                        }

                    } else {

                        switch (condition) {

                            case "Clear":
                                mainLayout.setBackgroundResource(R.drawable.bg_sunny);
                                break;

                            case "Clouds":
                                mainLayout.setBackgroundResource(R.drawable.bg_cloudy);
                                break;

                            case "Rain":
                            case "Drizzle":
                            case "Thunderstorm":
                                mainLayout.setBackgroundResource(R.drawable.bg_rain);
                                break;

                            default:
                                mainLayout.setBackgroundResource(R.drawable.bg_sunny);
                                break;
                        }
                    }

                    Log.d(TAG, "City: " + city);
                    Log.d(TAG, "Temp: " + temperature);
                    Log.d(TAG, "Feels Like: " + feelsLike);
                    Log.d(TAG, "Humidity: " + humidity);
                    Log.d(TAG, "Weather: " + description);
                    Log.d(TAG, "Wind Speed: " + windSpeed);
                    tvCity.setText(city);
                    tvTemp.setText(Math.round(temperature) + "°C");
                    tvDesc.setText(description);
                    tvFeels.setText("Feels like " + Math.round(feelsLike) + "°C");
                    tvHumidity.setText("Humidity " + humidity + "%");
                    tvWind.setText("Wind " + windSpeed + " km/h");
                    WeatherCache.saveWeather(
                            MainActivity.this,
                            city,
                            temperature,
                            feelsLike,
                            humidity,
                            windSpeed,
                            description,
                            iconCode,
                            condition,
                            isNight
                    );
                    progressBar.setVisibility(View.GONE);
                    btnRetry.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);

                } else {
                    Log.d(TAG, "FAILED: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                Log.d(TAG, "ERROR: " + t.getMessage());
                progressBar.setVisibility(View.GONE);
                btnRetry.setVisibility(View.VISIBLE);
                swipeRefresh.setRefreshing(false);
            }
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SEARCH_REQUEST && resultCode == RESULT_OK) {

            String city = data.getStringExtra("city");
            fetchWeatherByCity(city);
        }
    }
    private void fetchWeatherByCity(String cityName) {
        progressBar.setVisibility(View.VISIBLE);

        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

        Call<WeatherResponse> call = apiInterface.getWeatherByCity(
                cityName,
                Constants.API_KEY,
                "metric"
        );

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {

                if (response.isSuccessful() && response.body() != null)  {

                    WeatherResponse data = response.body();
                    long sunrise = data.sys.sunrise;
                    long sunset = data.sys.sunset;
                    long currentTime = data.dt;
                    String city = data.name;
                    double temperature = data.main.temp;
                    double feelsLike = data.main.feels_like;
                    int humidity = data.main.humidity;
                    String description = data.weather.get(0).description;
                    double windSpeed = data.wind.speed;
                    String condition = data.weather.get(0).main;
                    String iconCode = data.weather.get(0).icon;

                    tvCity.setText(city);
                    tvTemp.setText(Math.round(temperature) + "°C");
                    tvDesc.setText(description);
                    tvFeels.setText("Feels like " + Math.round(feelsLike) + "°C");
                    tvHumidity.setText("Humidity " + humidity + "%");
                    tvWind.setText("Wind " + windSpeed + " km/h");
                    boolean isNight = currentTime < sunrise || currentTime > sunset;
                    WeatherCache.saveWeather(
                            MainActivity.this,
                            city,
                            temperature,
                            feelsLike,
                            humidity,
                            windSpeed,
                            description,
                            iconCode,
                            condition,
                            isNight
                    );
                    progressBar.setVisibility(View.GONE);
                    btnRetry.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    // Update background
                    if (isNight) {

                        switch (condition) {

                            case "Clear":
                                mainLayout.setBackgroundResource(R.drawable.bg_night);
                                break;

                            case "Clouds":
                                mainLayout.setBackgroundResource(R.drawable.bg_cloudy_night);
                                break;

                            case "Rain":
                            case "Drizzle":
                            case "Thunderstorm":
                                mainLayout.setBackgroundResource(R.drawable.bg_rain_night);
                                break;

                            default:
                                mainLayout.setBackgroundResource(R.drawable.bg_night);
                                break;
                        }

                    } else {

                        switch (condition) {

                            case "Clear":
                                mainLayout.setBackgroundResource(R.drawable.bg_sunny);
                                break;

                            case "Clouds":
                                mainLayout.setBackgroundResource(R.drawable.bg_cloudy);
                                break;

                            case "Rain":
                            case "Drizzle":
                            case "Thunderstorm":
                                mainLayout.setBackgroundResource(R.drawable.bg_rain);
                                break;

                            default:
                                mainLayout.setBackgroundResource(R.drawable.bg_sunny);
                                break;
                        }
                    }

                    // Update icon
                   // String iconCode = data.weather.get(0).icon;
                    String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@4x.png";

                    Glide.with(MainActivity.this)
                            .load(iconUrl)
                            .into(imgWeather);

                }
                else if(response.code() == 404) {

                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "City not found", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {

                progressBar.setVisibility(View.GONE);
                btnRetry.setVisibility(View.VISIBLE);
                swipeRefresh.setRefreshing(false);

                Toast.makeText(MainActivity.this,
                        "No internet connection",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}