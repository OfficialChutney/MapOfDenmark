package com.mapofdenmark.Controller.UIControllers;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.View.Pin;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.transform.Affine;

import java.util.HashMap;
import java.util.Map;

public class MapViewController {

    private Map<Integer, VBox> viaAddresses;

    private Map<Pin, Menu> pins;

    @FXML
    private Text UITitleScreen;

    @FXML
    private VBox addresses;

    @FXML
    private Button addViaRoute;

    @FXML
    private Button deleteViaRoute;

    @FXML
    private CheckMenuItem debugFPS;

    @FXML
    private ListView<String> stringListView;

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
    private Button findRoute;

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
    private MenuItem showDirectionsPane;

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

    @FXML
    private Menu pinMenu;

    @FXML
    private CheckMenuItem debugKDNearest;

    @FXML
    private CheckMenuItem debugDjikstraST;

    private Affine trans;

//LeftPane UI
    @FXML
    public void initialize() {
        viaAddresses = new HashMap<>();
        pins = new HashMap<>();
        trans = new Affine();
        mapCanvas.widthProperty().bind(mapCanvasPane.widthProperty());
        mapCanvas.heightProperty().bind(mapCanvasPane.heightProperty());
    }

    public Button getFindRoute(){ return findRoute; }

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

    public CheckMenuItem getDebugKDNearest() {
        return debugKDNearest;
    }

    public CheckMenuItem getDebugDjikstraST() {
        return debugDjikstraST;
    }

    public CheckMenuItem getDarkMode() { return darkMode; }

    public CheckMenuItem getGrayScale() { return grayScale; }

    public CheckMenuItem getDebugFullGeometry(){
        return debugFullGeometry;
    }

    public CheckMenuItem getDebugViewMargin(){
        return debugViewMargin;
    }

    public CheckMenuItem getShowFPS() {return debugFPS; }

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

    public MenuItem getShowDirectionsPane() {
        return showDirectionsPane;
    }

    //Right Panel UI
    public Pane getDirectionsPane() { return directionsPane; }

    public ListView<String> getStringListView() {
        return stringListView;
    }

    public Pair<Integer, VBox> createViaAddressBox() {

        if(viaAddresses.size() >= 3) {
            return null;
        }

        VBox viaAddressBox = new VBox();
        viaAddressBox.setPrefSize(170.0, 170.0);

        Text fromLabel = new Text("Via Address:");
        fromLabel.setWrappingWidth(96.0);

        TextField viaAddress = new TextField();
        viaAddress.setPrefHeight(25.0);
        viaAddress.setStyle("-fx-background-color: #b2bec3;");

        ListView<String> viaListView = new ListView<>();
        viaListView.setPrefWidth(170.0);

        viaAddressBox.getChildren().addAll(fromLabel, viaAddress, viaListView);
        int id = viaAddresses.size();
        viaAddresses.put(id, viaAddressBox);
        int index = addresses.getChildren().size();
        Node fromAddress = addresses.getChildren().getLast();
        addresses.getChildren().set(index - 1, viaAddressBox);
        addresses.getChildren().add(fromAddress);

        return new Pair<>(id, viaAddressBox);
    }

    public int deleteViaAddress() {

        if(viaAddresses.isEmpty()) {
            return -1;
        }

        VBox vboxToRemove = (VBox) addresses.getChildren().remove(addresses.getChildren().size() - 2);
        int idToRemove = -1;
        for (Map.Entry<Integer, VBox> entry : viaAddresses.entrySet()) {
            if(entry.getValue().equals(vboxToRemove)) {
                idToRemove = entry.getKey();
                viaAddresses.remove(idToRemove);
                break;
            }
        }

        return idToRemove;
    }

    public Button getAddViaRoute() {
        return addViaRoute;
    }

    public Button getDeleteViaRoute() {
        return deleteViaRoute;
    }

    public Text getUITitleScreen() {
        return UITitleScreen;
    }

    public Affine getTrans() {
        return trans;
    }

    public Menu addPin(Pin pin) {
        Menu menu = new Menu(pin.getName());
        MenuItem jumpToPin = new MenuItem("Jump To this Pin");
        jumpToPin.setId("jump");
        MenuItem deletePin = new MenuItem("Delete this pin");
        deletePin.setId("delete");

        menu.getItems().add(jumpToPin);
        menu.getItems().add(deletePin);

        pinMenu.getItems().add(menu);
        pins.put(pin, menu);

        return menu;
    }

    public void deletePin(Pin pin) {

        if(pins.containsKey(pin)) {
            Menu menu = pins.remove(pin);
            pinMenu.getItems().remove(menu);

        }
    }

    public void deleteAllPins() {
        pinMenu.getItems().clear();
        pins.clear();
    }


}
