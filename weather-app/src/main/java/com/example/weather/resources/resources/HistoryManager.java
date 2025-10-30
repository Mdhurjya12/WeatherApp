package com.example.weather;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class HistoryManager {
    private final Path histFile = Paths.get(System.getProperty("user.home"), ".weather_history.txt");

    public void save(WeatherModel model) {
        try {
            String line = String.format("%s | %s | %.1f°C | %d%% | %.1f m/s | %s%n",
                Instant.ofEpochSecond(model.getTimestamp()).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                model.getCity(), model.getTempC(), model.getHumidity(), model.getWindSpeed(), model.getCondition()
            );
            Files.writeString(histFile, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Could not save history: " + e.getMessage());
        }
    }

    public List<String> loadAll() {
        try {
            if (!Files.exists(histFile)) return Collections.emptyList();
            return Files.readAllLines(histFile);
        } catch (IOException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}