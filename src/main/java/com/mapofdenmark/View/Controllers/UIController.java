package com.mapofdenmark.View.Controllers;

import com.mapofdenmark.Model.Elements.Address;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class UIController {

    @FXML
    private ListView<Address> addressDirectionsList;

    @FXML
    private CheckMenuItem darkMode;

    @FXML
    private CheckMenuItem debugFullGeometry;

    @FXML
    private CheckMenuItem debugViewMargin;

    @FXML
    private MenuItem deleteLastPin;

    @FXML
    private MenuItem deletePins;

    @FXML
    private Pane directionsPane;

    @FXML
    private Label findRoute;

    @FXML
    private VBox fromAddressBox;

    @FXML
    private ListView<Address> fromListView;

    @FXML
    private TextField fromaddress;

    @FXML
    private CheckMenuItem grayScale;

    @FXML
    private CheckMenuItem hideLeftPane;

    @FXML
    private CheckMenuItem hidePins;

    @FXML
    private Label hoverInfoLabel;

    @FXML
    private Pane hoverPane;

    @FXML
    private Pane leftPane;

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private Canvas mapCanvas;

    @FXML
    private StackPane mapCanvasPane;

    @FXML
    private CheckMenuItem placePins;

    @FXML
    private CheckMenuItem randomColor;

    @FXML
    private CheckMenuItem showDirectionsPane;

    @FXML
    private VBox toAddressBox;

    @FXML
    private ListView<Address> toListView;

    @FXML
    private TextField toaddress;

    @FXML
    private CheckMenuItem transportModeBicycle;

    @FXML
    private CheckMenuItem transportModeCar;

    @FXML
    private CheckMenuItem transportModeWalking;

    @FXML
    private Canvas zoomBarCanvas;

    @FXML
    private VBox zoomBox;

    @FXML
    private StackPane zoomContainer;

    @FXML
    private Text zoomText;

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

    public Pane getLeftPane() {
        return leftPane;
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

    //Top Menu UI

    public CheckMenuItem getHideLeftPane() {
        return hideLeftPane;
    }

    public CheckMenuItem getShowDirectionsPane() {
        return showDirectionsPane;
    }

    //Right Panel UI
    public Pane getDirectionsPane() { return directionsPane; }

    public ListView<Address> getAddressDirectionsList() {
        return addressDirectionsList;
    }


}
