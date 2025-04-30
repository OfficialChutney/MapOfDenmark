package com.mapofdenmark.View.Controllers;

import com.mapofdenmark.Model.Elements.Address;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class UIController {

    @FXML
    private CheckMenuItem debugFullGeometry;

    @FXML
    private CheckMenuItem debugViewMargin;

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
    private CheckMenuItem randomColor;

    @FXML
    private CheckMenuItem hidePins;

    @FXML
    private MenuItem deletePins;

    @FXML
    private MenuItem deleteLastPin;

    @FXML
    private Label findRoute;

    @FXML
    private CheckMenuItem placePins;

    @FXML
    private CheckMenuItem hideLeftPane;

    @FXML
    private CheckMenuItem transportModeWalking;

    @FXML
    private CheckMenuItem transportModeBicycle;

    @FXML
    private CheckMenuItem transportModeCar;

    @FXML
    private CheckMenuItem darkMode;

    @FXML
    private CheckMenuItem debugMode;

    @FXML
    private CheckMenuItem grayScale;

    @FXML
    private Label hoverInfoLabel;

    @FXML
    private Pane hoverPane;

    @FXML
    private TitledPane directionsPane;

    @FXML
    private ListView<Address> addressDirectionsList;


    //LeftPane UI
    public Label getRouteMenu(){ return findRoute; }

    public TextField getFromaddress() { return fromaddress; }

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

    public CheckMenuItem getHideLeftPane() {
        return hideLeftPane;
    }

    public CheckMenuItem getRandomColor() {
        return randomColor;
    }

    public CheckMenuItem getHidePins() {
        return hidePins;
    }

    public MenuItem getDeletePins() {
        return deletePins;
    }

    public MenuItem getDeleteLastPin() {
        return deleteLastPin;
    }

    public CheckMenuItem getPlacePins() {
        return placePins;
    }

    public CheckMenuItem getTransportModeWalking() {
        return transportModeWalking;
    }

    public CheckMenuItem getTransportModeBicycle() {
        return transportModeBicycle;
    }

    public CheckMenuItem getTransportModeCar() {
        return transportModeCar;
    }

    public CheckMenuItem getDarkMode() { return darkMode; }

    public CheckMenuItem getGrayScale() { return grayScale; }

    public CheckMenuItem getDebugFullGeometry(){
        return debugFullGeometry;
    }

    public CheckMenuItem getDebugViewMargin(){
        return debugViewMargin;
    }

    //Canvas UI
    public Canvas getMapCanvas() {
        return mapCanvas;
    }

    public Text getZoomText() { return zoomText; }

    public Canvas getZoomBarCanvas() {
        return zoomBarCanvas;
    }

    public StackPane getMapCanvasPane(){
        return mapCanvasPane;
    }

    public Label getHoverInfoLabel() {
        return hoverInfoLabel;
    }

    public TitledPane getDirectionsPane() {
        return directionsPane;
    }

    public ListView<Address> getAddressDirectionsList() {
        return addressDirectionsList;
    }

    //Top Menu UI
    public CheckMenuItem getDebugMode() {
        return debugMode;
    }

    public Pane getLeftPane() {
        return leftPane;
    }

}
