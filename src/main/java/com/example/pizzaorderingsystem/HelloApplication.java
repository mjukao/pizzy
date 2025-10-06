package com.example.pizzaorderingsystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // โหลด SplashScreen.fxml เป็นหน้าแรก
        // Note: FXML file is expected to be in the same package (com.example.pizzaorderingsystem)
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SplashScreen.fxml"));

        // กำหนดขนาดหน้าต่าง
        Scene scene = new Scene(fxmlLoader.load(), 1080, 720);

        // **********************************************
        // ** สำคัญ: โหลดไฟล์ CSS เข้า Scene **
        // **********************************************
        // Note: style.css is expected to be in the same package (com.example.pizzaorderingsystem)
        String css = HelloApplication.class.getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);
        // **********************************************

        stage.setTitle("Pizza Order System - Welcome");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}