package com.example.weather;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class MainApp extends Application {
    private WeatherApiClient apiClient;
    private HistoryManager historyManager = new HistoryManager();

    @Override
    public void init() {
        apiClient = new WeatherApiClient();
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Weather Information App");

        TextField cityField = new TextField();
        cityField.setPromptText("Enter city name (e.g., London)");

        Button searchBtn = new Button("Search");
        Label resultLabel = new Label("No data");
        resultLabel.setWrapText(true);
        resultLabel.setFont(Font.font(14));

        // Unit toggle: C or F
        ToggleGroup unitGroup = new ToggleGroup();
        RadioButton cBtn = new RadioButton("°C");
        cBtn.setToggleGroup(unitGroup);
        cBtn.setSelected(true);
        RadioButton fBtn = new RadioButton("°F");
        fBtn.setToggleGroup(unitGroup);
        HBox unitBox = new HBox(10, new Label("Units:"), cBtn, fBtn);
        unitBox.setAlignment(Pos.CENTER_LEFT);

        // History list
        ListView<String> historyList = new ListView<>();
        historyList.getItems().addAll(historyManager.loadAll());

        searchBtn.setOnAction(ev -> {
            String city = cityField.getText().trim();
            if (city.isEmpty()) {
                showAlert("Input error", "Please enter a city name.");
                return;
            }
            // fetch in background thread to avoid blocking UI
            searchBtn.setDisable(true);
            resultLabel.setText("Loading...");
            new Thread(() -> {
                try {
                    WeatherModel m = apiClient.fetchCurrentWeatherByCity(city);
                    historyManager.save(m);
                    javafx.application.Platform.runLater(() -> {
                        String units = ((RadioButton)unitGroup.getSelectedToggle()).getText();
                        double temp = units.equals("°C") ? m.getTempC() : m.getTempF();
                        String out = String.format("%s : %.1f %s\nHumidity: %d%%\nWind: %.1f m/s\nCondition: %s",
                            m.getCity(), temp, units, m.getHumidity(), m.getWindSpeed(), m.getCondition());
                        resultLabel.setText(out);
                        historyList.getItems().clear();
                        historyList.getItems().addAll(historyManager.loadAll());
                        searchBtn.setDisable(false);
                    });
                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        showAlert("Error", "Failed to fetch weather: " + e.getMessage());
                        resultLabel.setText("No data");
                        searchBtn.setDisable(false);
                    });
                }
            }).start();
        });

        GridPane left = new GridPane();
        left.setVgap(10);
        left.setHgap(10);
        left.add(new Label("City:"), 0, 0);
        left.add(cityField, 1, 0);
        left.add(searchBtn, 1, 1);
        left.add(unitBox, 1, 2);
        left.add(resultLabel, 0, 3, 2, 1);

        VBox right = new VBox(10, new Label("History"), historyList);
        right.setPrefWidth(300);

        HBox root = new HBox(20, left, right);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 800, 400);
        stage.setScene(scene);
        stage.show();
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}