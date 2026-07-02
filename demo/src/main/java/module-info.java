module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
//
//    requires org.controlsfx.controls;
//    requires org.kordamp.bootstrapfx.core;
    requires tools.jackson.core;
    requires tools.jackson.databind;

    opens com.example.demo to javafx.fxml;
    exports com.example.demo;
//    exports com;
//    opens com to javafx.fxml;
//    exports com.example;
//    opens com.example to javafx.fxml;
    exports com.example.demo.canvasmodules;
    opens com.example.demo.canvasmodules to javafx.fxml;
}