package com.example.weather;

public class WeatherModel {
    private String city;
    private double tempC;
    private double tempF;
    private int humidity;
    private double windSpeed; // m/s
    private String condition;
    private long timestamp;

    public WeatherModel(String city, double tempC, int humidity, double windSpeed, String condition, long timestamp) {
        this.city = city;
        this.tempC = tempC;
        this.tempF = tempC * 9.0/5.0 + 32.0;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.condition = condition;
        this.timestamp = timestamp;
    }

    // getters
    public String getCity() { return city; }
    public double getTempC() { return tempC; }
    public double getTempF() { return tempF; }
    public int getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }
    public String getCondition() { return condition; }
    public long getTimestamp() { return timestamp; }
}