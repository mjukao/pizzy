package com.example.pizzaorderingsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SplashController {

    // เรียกจาก onAction ของปุ่มโปร่งใส
    public void handleStartButton(ActionEvent event) {
        try {
            // โหลดหน้า main.fxml ในแพ็กเกจเดียวกัน
            Parent root = FXMLLoader.load(getClass().getResource("main.fxml"));

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 1366, 800);

            // (ถ้าต้องการใช้ style.css ในหน้า main ด้วย)
            String css = getClass().getResource("style.css").toExternalForm();
            scene.getStylesheets().add(css);

            stage.setTitle("MaLee PIZZA – POS");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
            // กรณีหา FXML ไม่เจอ ให้เห็น stacktrace ใน console
        }
    }
}
