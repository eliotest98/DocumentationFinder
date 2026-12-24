package io.eliotesta98.Core;

import io.eliotesta98.Configuration.Config;
import io.eliotesta98.Configuration.ConfigFinder;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class JavaFxStarter extends Application {

    private static final double width = 700;
    private static final double height = 500;

    private Button backButton = new Button("Back");
    private Region spacer = new Region();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("DocumentationFinder");

        backButton.setOnAction(event -> primaryStage.setScene(new Scene(selectingPage(primaryStage), width, height)));

        Scene scene = new Scene(selectingPage(primaryStage), width, height);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox selectingPage(Stage primaryStage) {
        Config config = loadConfig();

        Label prompt = new Label("What you want to do?");

        RadioButton radioButton = new RadioButton("Search");
        radioButton.fire();
        RadioButton radioButton1 = new RadioButton("See Last Search");
        RadioButton radioButton2 = new RadioButton("Retrieve Config");
        RadioButton radioButton3 = new RadioButton("Version Gesture");

        ToggleGroup toggleGroup = new ToggleGroup();
        radioButton.setToggleGroup(toggleGroup);
        radioButton1.setToggleGroup(toggleGroup);
        radioButton2.setToggleGroup(toggleGroup);
        radioButton3.setToggleGroup(toggleGroup);

        Button selectedButton = new Button("Select");
        selectedButton.setOnAction(event -> {
            if (radioButton.isSelected()) {
                Scene scene = new Scene(searchPage(config), width, height);
                primaryStage.setScene(scene);
                primaryStage.show();
            } else if (radioButton1.isSelected()) {
                Scene scene = new Scene(seeLastSearch(config), 700, 500);
                primaryStage.setScene(scene);
                primaryStage.show();
            } else if (radioButton2.isSelected()) {
                Scene scene = new Scene(retrieveConfig(config), width, height);
                primaryStage.setScene(scene);
                primaryStage.show();
            } else if (radioButton3.isSelected()) {
                Scene scene = new Scene(versionAddRemove(config), width, height);
                primaryStage.setScene(scene);
                primaryStage.show();
            }
        });

        VBox vBox = new VBox(10, prompt, radioButton, radioButton1, radioButton2, radioButton3, selectedButton);
        vBox.setPadding(new Insets(15));
        return vBox;
    }

    private VBox versionAddRemove(Config config) {
        Label prompt = new Label("What you want to do?");
        HBox header = new HBox(10, prompt, spacer, backButton);
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("e.g. 1.8.8");

        Button addButton = new Button("Add");
        Button remove = new Button("Remove");
        HBox buttonGroup = new HBox(10, addButton, remove);

        TextArea resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setText(config.getUrls().toString());
        VBox.setVgrow(resultsArea, Priority.ALWAYS);

        addButton.setOnAction(event -> {
            try {
                config.getUrls().addUrl(searchField.getText());
                config.saveCurrentState(null);
                resultsArea.setText(config.getUrls().toString());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        remove.setOnAction(event -> {
            try {
                config.getUrls().removeUrl(searchField.getText());
                config.saveCurrentState(null);
                resultsArea.setText(config.getUrls().toString());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        VBox vBox = new VBox(10, header, searchField, buttonGroup, resultsArea);
        vBox.setPadding(new Insets(15));
        return vBox;
    }

    private VBox seeLastSearch(Config config) {
        Label prompt = new Label("Last Search");
        HBox header = new HBox(10, prompt, spacer, backButton);
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextArea resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setText(config.getResults().toString());
        VBox.setVgrow(resultsArea, Priority.ALWAYS);

        VBox vBox = new VBox(10, header, resultsArea);
        vBox.setPadding(new Insets(15));
        return vBox;
    }

    private VBox retrieveConfig(Config config) {
        Label prompt = new Label("Configs Saved");
        HBox header = new HBox(10, prompt, spacer, backButton);
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextArea resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setText(config.getUrls().toString());
        VBox.setVgrow(resultsArea, Priority.ALWAYS);

        VBox vBox = new VBox(10, header, resultsArea);
        vBox.setPadding(new Insets(15));
        return vBox;
    }

    private VBox searchPage(Config config) {
        Label prompt = new Label("What do you want to search?");
        HBox header = new HBox(10, prompt, spacer, backButton);
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("e.g. org.bukkit.Material, Material.getMaterial or Material");

        Button searchButton = new Button("Search");

        TextArea resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setPromptText("Results will appear here...");
        VBox.setVgrow(resultsArea, Priority.ALWAYS);

        searchButton.setOnAction(event -> runSearch(searchField, resultsArea, searchButton, config));

        VBox vBox = new VBox(10, header, searchField, searchButton, resultsArea);
        vBox.setPadding(new Insets(15));
        return vBox;
    }

    private void runSearch(TextField searchField, TextArea resultsArea, Button searchButton, Config config) {
        String input = searchField.getText().strip();
        if (input.isEmpty()) {
            resultsArea.setText("Please type something to search.");
            return;
        }

        // La ricerca impiega tempo: la eseguiamo in un thread separato
        // così la finestra non si blocca.
        searchButton.setDisable(true);
        resultsArea.setText("Searching...");

        new Thread(() -> {
            try {
                List<String> terms = Arrays.asList(input.split("\\s+"));

                Searcher searcher = new Searcher(config, terms);
                Map<String, List<String>> results = searcher.search();
                config.saveAsYaml(results);

                Platform.runLater(() -> showResults(results, resultsArea));
            } catch (Exception e) {
                Platform.runLater(() -> resultsArea.setText("Error: " + e.getMessage()));
            } finally {
                Platform.runLater(() -> searchButton.setDisable(false));
            }
        }).start();
    }

    private Config loadConfig() {
        return new Config(ConfigFinder.find());
    }

    private void showResults(Map<String, List<String>> results, TextArea resultsArea) {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : results.entrySet()) {
            text.append("Searched: ").append(entry.getKey()).append('\n');
            for (String url : entry.getValue()) {
                text.append("  -> ").append(url).append('\n');
            }
            if (entry.getValue().isEmpty()) {
                text.append("  -> NOT FOUND\n");
            }
            text.append('\n');
        }
        resultsArea.setText(text.toString());
    }

    public static void main(String[] args) {
        launch();
    }
}
