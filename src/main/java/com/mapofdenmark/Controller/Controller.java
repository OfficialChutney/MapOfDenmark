package com.mapofdenmark.Controller;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.View.Controllers.UIController;
import com.mapofdenmark.View.MapView;
import com.mapofdenmark.View.Pin;
import com.mapofdenmark.View.SearchBar;
import com.mapofdenmark.View.View;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.awt.geom.Point2D;
import java.util.Map;

import static com.mapofdenmark.View.MapUtil.canvasToLatLon;

public class Controller {
    private double lastX;
    private double lastY;
    private View view;
    private Model model;
    private boolean placePins;

    // Hover information transitions
    private PauseTransition hoverTimer;
    private FadeTransition fadeIn;
    private UIController uiController;
    private TransportOption transportOption;
    private static boolean objectFileDone = false;

    public Controller() {
        view = new View(this);
        model = new Model(view);

    }


    private void initializeProgram(String name) {
        view.startMapApplication(name);
        initializePan();
        initializeZoom();
        initializeDebugMode();
        initializeCanvasListener();
        initializeHover();
        initializePan();
        initializeColorModes();
        initializePins();
        initializeUIPane();
        initializeFindRouteButton();
        initializePathChoiceButtons();
        model.requestRedraw();
    }

    private void initializePan() {
        uiController.getMapCanvas().setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
        });

        uiController.getMapCanvas().setOnMouseDragged(e -> {
            double dx = e.getX() - lastX;
            double dy = e.getY() - lastY;

            if (e.isPrimaryButtonDown()) {
                view.pan(dx, dy);
                model.requestRedraw();
            }
            lastX = e.getX();
            lastY = e.getY();
        });
    }

    private void initializeZoom() {
        uiController.getMapCanvas().setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.05 : 0.95;
            javafx.geometry.Point2D sceneCoords = view.getMapCanvas().localToScene(e.getX(), e.getY());
            view.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
            model.requestRedraw();
        });
    }

    private void initializeDebugMode() {
        uiController.getDebugViewMargin().selectedProperty().addListener((obs, was, isNow) -> {
            view.setDebugPadding(isNow);
            model.requestRedraw();
        });
        uiController.getDebugFullGeometry().selectedProperty().addListener((obs, was, isNow) -> {
            view.setDebugDecimation(isNow);
            model.requestRedraw();
        });
        uiController.getShowFPS().selectedProperty().addListener((obs, was, isNow) -> {
            view.setShowFPS(isNow);
            model.requestRedraw();
        });
    }

    public void initializePathChoiceButtons() {
        CheckMenuItem bike = uiController.getTransportModeBicycle();
        CheckMenuItem walk = uiController.getTransportModeWalking();
        CheckMenuItem car = uiController.getTransportModeCar();

        bike.selectedProperty().addListener((obs, was, isSelected) -> {
            if (isSelected) {
                walk.setSelected(false);
                car.setSelected(false);
                transportOption = TransportOption.BIKE;
            } else if (transportOption == TransportOption.BIKE) transportOption = null;
        });
        walk.selectedProperty().addListener((obs, was, isSelected) -> {
            if (isSelected) {
                bike.setSelected(false);
                car.setSelected(false);
                transportOption = TransportOption.WALK;
            } else if (transportOption == TransportOption.WALK) transportOption = null;
        });
        car.selectedProperty().addListener((obs, was, isSelected) -> {
            if (isSelected) {
                bike.setSelected(false);
                walk.setSelected(false);
                transportOption = TransportOption.CAR;
            } else if (transportOption == TransportOption.CAR) transportOption = null;
        });
    }

    private void initializeColorModes() {
        //Color Listeners Start:
        uiController.getRandomColor().selectedProperty().addListener((obs, was, place) -> {
            view.setEpilepsyMode(place);
            model.requestRedraw();
        });

        uiController.getGrayScale().selectedProperty().addListener((obs, was, place) -> {
            view.setColorGrayMode(place);
            model.requestRedraw();
        });

        uiController.getDarkMode().selectedProperty().addListener((obs, was, place) -> {
            view.setColorDarkMode(place);
            model.requestRedraw();
        });
    }

    private void initializePins() {
        uiController.getMapCanvas().setOnMouseClicked(e -> {
            if (placePins) {
                Point2D.Float geo = canvasToLatLon(e.getX(), e.getY(),view.getMapBound(), uiController.getMapCanvas(), uiController.getTrans());
                model.addPin(new Pin(geo));
            }
        });

        //Pin Logic Start:
        uiController.getHidePins().selectedProperty().addListener((obs, was, hide) -> {
            view.setShowPins(!hide);
        });
        uiController.getDeletePins().setOnAction(e -> {
            model.deletePins();
        });
        uiController.getDeleteLastPin().setOnAction(e -> {
            model.deleteLastPin();
        });
        uiController.getPlacePins().selectedProperty().addListener((obs, was, place) -> {
            placePins = place;
            uiController.getMapCanvas().setCursor(place ? Cursor.CROSSHAIR : Cursor.DEFAULT);
        });
        // Pin Logic End:
    }

    private void initializeFindRouteButton() {
        // Route button click to trigger pathfinding
        uiController.getFindRoute().setOnAction(e -> {
            model.findRoute(transportOption, view.getSelectedAddresses());
            uiController.getShowDirectionsPane().fire();
        });

        uiController.getAddViaRoute().setOnAction(e -> {
            Map.Entry<Integer, VBox> entry = uiController.createViaAddressBox();
            if (entry != null) {
                view.createViaAddress(entry);
            }

        });

        uiController.getDeleteViaRoute().setOnAction(e -> {
            int id = uiController.deleteViaAddress();

            if (id != -1) {
                view.removeViaAddress(id);
            }

        });

        // Ensure only one transport mode is selected at a time
    }

    private void initializeHover() {
        uiController.getMapCanvas().setOnMouseMoved(e -> {
            view.handleHover(e.getX(), e.getY(), uiController.getHoverInfoLabel());
        });
    }

    private void initializeUIPane() {
        // Left pane hover to adjust opacity
        uiController.getLeftPane().setOnMouseEntered(e -> uiController.getLeftPane().setOpacity(0.9));
        uiController.getLeftPane().setOnMouseExited(e -> uiController.getLeftPane().setOpacity(0.5));

        // Left pane hide button functionality
        uiController.getHideLeftPane().selectedProperty().addListener((obs, was, isSelected) -> {
            uiController.getLeftPane().setVisible(!isSelected);
            uiController.getLeftPane().setManaged(!isSelected);
        });

        // Right pane hide button functionality
        uiController.getShowDirectionsPane().setOnAction(e -> {
            boolean nextVisible = !uiController.getDirectionsPane().isVisible();
            uiController.getDirectionsPane().setVisible(nextVisible);
            uiController.getDirectionsPane().setManaged(nextVisible);
            if (nextVisible) uiController.getDirectionsPane().toFront();
        });

        // Skift tekst baseret på om pane’en er synlig
        uiController.getShowDirectionsPane().textProperty().bind(
                javafx.beans.binding.Bindings.when(uiController.getDirectionsPane().visibleProperty())
                        .then("Skjul Højre Panel")
                        .otherwise("Vis Højre Panel")
        );
    }

    public void initializeCanvasListener() {
        uiController.getMapCanvas().widthProperty().addListener(e -> model.requestRedraw());
        uiController.getMapCanvas().heightProperty().addListener(e -> model.requestRedraw());
    }

    public void addEventToSearchBar(SearchBar searchBar) {
        TextField searchField = searchBar.getSearchField();
        ListView<Address> listView = searchBar.getListView();

        searchField.textProperty().addListener((obs, oldText, newText) ->
                model.updateSearchResults(searchBar, newText)
        );

        searchField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                // Vent til fokus‐ændringen er “fuldført”
                Platform.runLater(() -> {
                    if (!listView.isFocused()) {
                        searchBar.hideList();
                    }
                });
            }
        });

        listView.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                searchBar.hideList();
            }
        });

        listView.setOnMouseClicked(event -> {
            searchBar.handleSelection();
            System.out.println("clicked");
        });

        listView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                searchBar.handleSelection();
            }
        });

        searchField.setPromptText(" 🔍 Search address...");
        searchField.setStyle("-fx-prompt-text-fill: gray;");
    }



    public void startParsing(String file) {
        model.startParsing(view.startLoader(), file);
    }

    public void parsingDone(String name) {
        initializeProgram(name);
    }

    public void start() {
        view.startLauncher();
    }

    public Model getModel() {
        return model;
    }

    public static boolean isObjectFileDone() {
        return objectFileDone;
    }

    public static void setObjectFileDone(boolean objectFileDone) {
        Controller.objectFileDone = objectFileDone;
    }

    public UIController getUiController(){
        return uiController;
    }

    public void requestHoverRoadName(Point2D.Float queryPoint) {
        model.requestHoverRoadName(queryPoint);
    }

    public void requestRedraw() {
        model.requestRedraw();
    }

    public void setUiController(UIController controller) {
        this.uiController = controller;
    }

}
