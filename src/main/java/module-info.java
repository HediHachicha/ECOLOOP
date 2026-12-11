module com.ecoloop.ecoloop {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.ecoloop.ecoloop to javafx.fxml;
    opens com.ecoloop.ecoloop.controller to javafx.fxml;

    exports com.ecoloop.ecoloop;
    exports com.ecoloop.ecoloop.controller;

    exports com.ecoloop.ecoloop.model;
    exports com.ecoloop.ecoloop.service;
}