module com.mapofdenmark {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.controlsfx.controls;


    opens com.mapofdenmark to javafx.fxml;
    exports com.mapofdenmark;
}