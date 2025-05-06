package com.mapofdenmark.Controller;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Controller.UIControllers.MapViewController;
import com.mapofdenmark.View.Pin;
import com.mapofdenmark.View.SearchBar;
import com.mapofdenmark.View.View;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;

import java.awt.geom.Point2D;
import java.util.Optional;

import static com.mapofdenmark.Utility.MapUtil.canvasToLatLon;

public class Controller {
    private double lastX;
    private double lastY;
    private View view;
    private Model model;
    private boolean placePins;

    // Hover information transitions
    private PauseTransition hoverTimer;
    private FadeTransition fadeIn;
    private MapViewController mapViewController;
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
        mapViewController.getMapCanvas().setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
        });

        mapViewController.getMapCanvas().setOnMouseDragged(e -> {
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
        mapViewController.getMapCanvas().setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.05 : 0.95;
            javafx.geometry.Point2D sceneCoords = view.getMapCanvas().localToScene(e.getX(), e.getY());
            view.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
            model.requestRedraw();
        });
    }

    private void initializeDebugMode() {
        mapViewController.getDebugViewMargin().selectedProperty().addListener((obs, was, isNow) -> {
            view.setDebugPadding(isNow);
            model.requestRedraw();
        });
        mapViewController.getDebugFullGeometry().selectedProperty().addListener((obs, was, isNow) -> {
            view.setDebugDecimation(isNow);
            model.requestRedraw();
        });
        mapViewController.getShowFPS().selectedProperty().addListener((obs, was, isNow) -> {
            view.setShowFPS(isNow);
            model.requestRedraw();
        });

        mapViewController.getDebugDjikstraST().selectedProperty().addListener((obs, was, isNow) -> {
            model.setVisualizeDjikstra(isNow);
        });

        mapViewController.getDebugKDNearest().selectedProperty().addListener((obs, was, isNow) -> {
            model.setVisualizeNearestSearch(isNow);
        });
    }

    public void initializePathChoiceButtons() {
        CheckMenuItem bike = mapViewController.getTransportModeBicycle();
        CheckMenuItem walk = mapViewController.getTransportModeWalking();
        CheckMenuItem car = mapViewController.getTransportModeCar();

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
        mapViewController.getRandomColor().selectedProperty().addListener((obs, was, place) -> {
            view.setEpilepsyMode(place);
            model.requestRedraw();
        });

        mapViewController.getGrayScale().selectedProperty().addListener((obs, was, place) -> {
            view.setColorGrayMode(place);
            model.requestRedraw();
        });

        mapViewController.getDarkMode().selectedProperty().addListener((obs, was, place) -> {
            view.setColorDarkMode(place);
            model.requestRedraw();
        });
    }

    private void initializePins() {
        mapViewController.getMapCanvas().setOnMouseClicked(e -> {
            if (placePins) {
                Point2D.Float geo = canvasToLatLon(e.getX(), e.getY(), view.getMapBound(), mapViewController.getMapCanvas(), mapViewController.getTrans());
                TextInputDialog dialog = new TextInputDialog("Name...");
                dialog.setTitle("Add new pin");
                dialog.setHeaderText("Enter the name of your pin");
                dialog.setContentText("Name:");
                Optional<String> result = dialog.showAndWait();
                result.ifPresent(name -> {
                    Pin pin = new Pin(geo, name);


                    for (MenuItem item : mapViewController.addPin(pin).getItems()) {

                        if (item.getId().equalsIgnoreCase("jump")) {

                            item.setOnAction(f -> {
                                requestRedraw(pin.getBound());
                            });

                        } else if (item.getId().equalsIgnoreCase("delete")) {
                            item.setOnAction(f -> {
                                model.removePin(pin);
                                mapViewController.deletePin(pin);
                            });
                        }

                    }
                    model.addPin(pin);
                });
            }
        });

        //Pin Logic Start:
        mapViewController.getHidePins().

                selectedProperty().

                addListener((obs, was, hide) ->

                {
                    view.setShowPins(!hide);
                    model.requestRedraw();
                });
        mapViewController.getDeletePins().

                setOnAction(e ->

                {
                    mapViewController.deleteAllPins();
                    model.deleteAllPins();
                });
        mapViewController.getPlacePins().

                selectedProperty().

                addListener((obs, was, place) ->

                {
                    placePins = place;
                    mapViewController.getMapCanvas().setCursor(place ? Cursor.CROSSHAIR : Cursor.DEFAULT);
                });
        // Pin Logic End:
    }

    private void initializeFindRouteButton() {
        // Route button click to trigger pathfinding
        mapViewController.getFindRoute().setOnAction(e -> {
            model.findRoute(transportOption, view.getSelectedAddresses());

            if (!mapViewController.getDirectionsPane().visibleProperty().get()) {
                mapViewController.getShowDirectionsPane().fire();
            }
        });

        mapViewController.getAddViaRoute().setOnAction(e -> {
            Pair<Integer, VBox> pair = mapViewController.createViaAddressBox();
            if (pair != null) {
                view.createViaAddress(pair);
            }

        });

        mapViewController.getDeleteViaRoute().setOnAction(e -> {
            int id = mapViewController.deleteViaAddress();

            if (id != -1) {
                view.removeViaAddress(id);
            }

        });

        // Ensure only one transport mode is selected at a time
    }

    private void initializeHover() {
        mapViewController.getMapCanvas().setOnMouseMoved(e -> {
            view.handleHover(e.getX(), e.getY(), mapViewController.getHoverInfoLabel());
            model.requestNearestRoadDraw(e.getX(), e.getY(), mapViewController.getMapCanvas(), mapViewController.getTrans());
        });
    }

    private void initializeUIPane() {
        // Left pane hover to adjust opacity
        mapViewController.getLeftPane().setOnMouseEntered(e -> mapViewController.getLeftPane().setOpacity(0.9));
        mapViewController.getLeftPane().setOnMouseExited(e -> mapViewController.getLeftPane().setOpacity(0.5));

        // Left pane hide button functionality
        mapViewController.getHideLeftPane().selectedProperty().addListener((obs, was, isSelected) -> {
            mapViewController.getLeftPane().setVisible(!isSelected);
            mapViewController.getLeftPane().setManaged(!isSelected);
        });

        // Right pane hide button functionality
        mapViewController.getShowDirectionsPane().setOnAction(e -> {
            boolean nextVisible = !mapViewController.getDirectionsPane().isVisible();
            mapViewController.getDirectionsPane().setVisible(nextVisible);
            mapViewController.getDirectionsPane().setManaged(nextVisible);
            if (nextVisible) mapViewController.getDirectionsPane().toFront();
        });

        // Skift tekst baseret på om pane’en er synlig
        mapViewController.getShowDirectionsPane().textProperty().bind(
                javafx.beans.binding.Bindings.when(mapViewController.getDirectionsPane().visibleProperty())
                        .then("Skjul Højre Panel")
                        .otherwise("Vis Højre Panel")
        );
    }

    public void initializeCanvasListener() {
        mapViewController.getMapCanvas().widthProperty().addListener(e -> model.requestRedraw());
        mapViewController.getMapCanvas().heightProperty().addListener(e -> model.requestRedraw());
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

    public MapViewController getUiController() {
        return mapViewController;
    }

    public void requestHoverRoadName(Point2D.Float queryPoint, double screenX, double screenY, Bound currentBound) {
        model.requestHoverRoadName(queryPoint, screenX, screenY, mapViewController.getMapCanvas(), currentBound);
    }

    public void requestRedraw(Bound bound, boolean djikstraRun) {
        model.requestRedraw(bound, djikstraRun);
    }

    public void requestRedraw(Bound bound) {
        model.requestRedraw(bound);
    }

    public void requestRedraw() {
        model.requestRedraw();
    }

    public void setUiController(MapViewController controller) {
        this.mapViewController = controller;
    }

}
