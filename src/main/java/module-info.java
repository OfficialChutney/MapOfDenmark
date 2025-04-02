module com.mapofdenmark {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.controlsfx.controls;
    requires java.desktop;
    requires java.xml;

    // Eksporterer og åbner Main moduler
    exports com.mapofdenmark;
    opens com.mapofdenmark to javafx.fxml;

    // Eksporterer og åbner Controller moduler
    exports com.mapofdenmark.Controller;
    opens com.mapofdenmark.Controller to javafx.fxml;

    // Eksporterer og åbner Model moduler
    exports com.mapofdenmark.Model;
    opens com.mapofdenmark.Model to javafx.fxml;
    exports com.mapofdenmark.Model.ADT;
    opens com.mapofdenmark.Model.ADT to javafx.fxml;
    exports com.mapofdenmark.Model.Elements;
    opens com.mapofdenmark.Model.Elements to javafx.fxml;
    exports com.mapofdenmark.Model.Graph.GraphADT;
    opens com.mapofdenmark.Model.Graph.GraphADT to javafx.fxml;

    // Eksporterer og åbner View moduler
    exports com.mapofdenmark.View;
    opens com.mapofdenmark.View to javafx.fxml;
}
