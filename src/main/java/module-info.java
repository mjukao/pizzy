module com.example.pizzaorderingsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires com.dlsc.formsfx;

    opens com.example.pizzaorderingsystem to javafx.fxml;
    exports com.example.pizzaorderingsystem;
}