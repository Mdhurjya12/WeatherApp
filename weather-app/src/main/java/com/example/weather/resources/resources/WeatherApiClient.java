package com.example.weather;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class WeatherApiClient {
    private final String apiKey;
    private final HttpClient http;

    public WeatherApiClient() {
        this.apiKey = loadApiKey();
        this.http = HttpClient.newHttpClient();
    }

    private String loadApiKey() {
        // 1) Try env var
        String env = System.getenv("OWM_API_KEY");
        if (env != null && !env.isBlank()) return env.trim();
        // 2) Try resources config.properties
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                Properties p = new Properties();
                p.load(in);
                String k = p.getProperty("openweathermap.apikey");
                if (k != null && !k.isBlank()) return k.trim();
            }
        } catch (IOException e) {
            // ignore
        }
        throw new RuntimeException("OpenWeatherMap API key not found. Set OWM_API_KEY or add config.properties");
    }

    public WeatherModel fetchCurrentWeatherByCity(String city) throws IOException, InterruptedException {
        String url = String.format(
            "https://api.openweathermap.org/data/2.5/weather?q=%s&units=metric&appid=%s",
            URLEncoder.encode(city, "UTF-8"),
            apiKey
        );
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() != 200) {
            throw new IOException("API request failed: " + resp.statusCode() + " body: " + resp.body());
        }

        JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
        String name = json.get("name").getAsString();
        JsonObject main = json.getAsJsonObject("main");
        double temp = main.get("temp").getAsDouble();
        int humidity = main.get("humidity").getAsInt();
        double windSpeed = json.has("wind") ? json.getAsJsonObject("wind").get("speed").getAsDouble() : 0.0;
        String condition = json.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
        long dt = json.get("dt").getAsLong();
        return new WeatherModel(name, temp, humidity, windSpeed, condition, dt);
    }
}