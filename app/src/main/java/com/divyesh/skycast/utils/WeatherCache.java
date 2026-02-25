package com.divyesh.skycast.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class WeatherCache {

    private static final String PREF_NAME = "weather_pref";
    private static final String KEY_CITY = "city";
    private static final String KEY_TEMP = "temp";
    private static final String KEY_DESC = "desc";
    private static final String KEY_FEELS = "feels";
    private static final String KEY_HUMIDITY = "humidity";
    private static final String KEY_WIND = "wind";
    private static final String KEY_ICON = "icon";
    private static final String KEY_CONDITION = "condition";
    private static final String KEY_ISNIGHT = "isnight";

    public static void saveWeather(Context context,
                                   String city,
                                   double temp,
                                   double feels,
                                   int humidity,
                                   double wind,
                                   String desc,
                                   String icon,
                                   String condition,
                                   boolean isNight) {

        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();

        editor.putString(KEY_CITY, city);
        editor.putFloat(KEY_TEMP, (float) temp);
        editor.putFloat(KEY_FEELS, (float) feels);
        editor.putInt(KEY_HUMIDITY, humidity);
        editor.putFloat(KEY_WIND, (float) wind);
        editor.putString(KEY_DESC, desc);
        editor.putString(KEY_ICON, icon);
        editor.putString(KEY_CONDITION, condition);
        editor.putBoolean(KEY_ISNIGHT, isNight);

        editor.apply();
    }

    public static SharedPreferences getWeather(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}