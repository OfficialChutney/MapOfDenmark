module com.mapofdenmark {
    requires javafx.fxml;
    requires org.controlsfx.controls;
    requires jdk.compiler;
    requires jdk.unsupported.desktop;
    requires javafx.web;
    requires javafx.graphics;
    requires javafx.swing;
    requires java.sql;
    requires it.unimi.dsi.fastutil;
    requires jdk.jdi;
    requires jol.core;

    opens com.mapofdenmark to javafx.fxml;
    exports com.mapofdenmark;
    exports com.mapofdenmark.Model;
    opens com.mapofdenmark.Model to javafx.fxml;
    exports com.mapofdenmark.Model.ADT;
    opens com.mapofdenmark.Model.ADT to javafx.fxml;
    exports com.mapofdenmark.View;
    opens com.mapofdenmark.View to javafx.fxml;
    exports com.mapofdenmark.Model.Elements;
    opens com.mapofdenmark.Model.Elements to javafx.fxml;
    exports com.mapofdenmark.Model.Dijkstra.GraphADT;
    opens com.mapofdenmark.Model.Dijkstra.GraphADT to javafx.fxml;
    exports com.mapofdenmark.Model.searchEngine;
    opens com.mapofdenmark.Model.searchEngine to javafx.fxml;
    exports com.mapofdenmark.Controller.UIControllers;
    opens com.mapofdenmark.Controller.UIControllers to javafx.fxml;
    exports com.mapofdenmark.Utility;
    opens com.mapofdenmark.Utility to javafx.fxml;
}