package com.example.brickbreaker;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BrickBreakerApp extends Application {

    @Override
    public void start(Stage stage) {

        // Create game object

        GamePane gamePane = new GamePane();

        // Create game window

        Scene scene = new Scene(gamePane, 800, 600);

        // Set window title

        stage.setTitle("Brick Breaker Game");

        // Add scene to stage

        stage.setScene(scene);

        // Disable resizing

        stage.setResizable(false);

        // Display window

        stage.show();

        // Enable keyboard controls

        gamePane.requestFocus();

    }

    public static void main(String[] args) {

        launch(args);

    }

}