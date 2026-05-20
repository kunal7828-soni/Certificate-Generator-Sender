package com.certifyflow;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import com.certifyflow.database.SQLiteManager;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize SQLite DB
        SQLiteManager.initialize();
        
        URL fxmlLocation = getClass().getResource("/fxml/Dashboard.fxml");
        if (fxmlLocation == null) {
            System.err.println("Dashboard.fxml not found! Check your resources directory.");
            System.exit(1);
        }
        
        Parent root = FXMLLoader.load(fxmlLocation);
        Scene scene = new Scene(root, 1000, 700);
        
        primaryStage.setTitle("Certificate Sender");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
