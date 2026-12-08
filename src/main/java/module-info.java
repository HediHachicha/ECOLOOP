module com.ecoloop.ecoloop {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.ecoloop.ecoloop to javafx.fxml;
    exports com.ecoloop.ecoloop;
}