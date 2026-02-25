package com.divyesh.skycast.models;

import java.util.List;

public class WeatherResponse {

    public Main main;
    public List<Weather> weather;
    public Wind wind;
    public String name;
    public Sys sys;
    public long dt;
    public class Sys {
        public long sunrise;
        public long sunset;
        public String country;
    }
}
