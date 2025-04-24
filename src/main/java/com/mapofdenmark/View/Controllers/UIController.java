package com.mapofdenmark.View.Controllers;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.View.MapView;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class UIController {

    private MapView mapView;

    @FXML
    private ListView<Address> fromListView;

    @FXML
    private VBox fromAddressBox;

    @FXML
    private TextField fromaddress;

    @FXML
    private Pane leftPane;

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private Canvas mapCanvas;

    @FXML
    private Pane mapPane;

    @FXML
    private ListView<Address> toListView;

    @FXML
    private VBox toAddressBox;

    @FXML
    private TextField toaddress;

    @FXML
    private Canvas zoomBarCanvas;

    @FXML
    private VBox zoomBox;

    @FXML
    private StackPane zoomContainer;

    @FXML
    private Text zoomText;

    @FXML
    private StackPane mapCanvasPane;

    @FXML
    private Button findRouteButton;

    @FXML
    void findRoute(ActionEvent event) {
        mapView.findRoute();
    }

    public Canvas getMapCanvas() {
        return mapCanvas;
    }

    public Text getZoomText() {
        return zoomText;
    }

    public Canvas getZoomBarCanvas() {
        return zoomBarCanvas;
    }

    public StackPane getMapCanvasPane(){
        return mapCanvasPane;
    }

    public TextField getFromaddress() {
        return fromaddress;
    }

    public TextField getToaddress() {
        return toaddress;
    }

    public ListView<Address> getFromListView() {
        return fromListView;
    }

    public ListView<Address> getToListView() {
        return toListView;
    }

    public VBox getFromAddressBox() {
        return fromAddressBox;
    }

    public VBox getToAddressBox() {
        return toAddressBox;
    }

    public void setMapView(MapView mapView) {
        this.mapView = mapView;
    }
}
