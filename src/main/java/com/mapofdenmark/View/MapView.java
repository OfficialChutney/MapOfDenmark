package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.Pathfinder;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Place;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.View.Controllers.UIController;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.*;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.stage.WindowEvent;
import javafx.util.Duration;
import java.util.*;
import javax.imageio.ImageIO;
import java.awt.geom.Point2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * View component responsible for rendering and interacting with a map of Denmark.
 * Supports panning, zooming, route finding, pins, color-modes, and hover information.
 */
public class MapView {

    // Transform and graphics context
    private final Affine trans = new Affine();
    private GraphicsContext gc;

    // UI controller and stage
    private UIController controller;
    private Stage stage;
    private UI ui;

    // Underlying data model
    private final Model model;

    // Zoom settings
    private double initialZoomLevel;
    private double totalZoomFactor = 1.0;
    private int nodeDecimationInterval = 20;

    // Route planning
    private TransportOption transportOption;
    private List<Road> route;
    private List<Road> finalPath;

    // Color management
    private final Random rand = new Random();
    private Color waterColor = Color.TRANSPARENT;
    private final BooleanProperty randomColorBoolean = new SimpleBooleanProperty();
    private final BooleanProperty darkModeBoolean = new SimpleBooleanProperty();
    private final BooleanProperty grayScaleBoolean = new SimpleBooleanProperty();

    // Pins
    private final List<Pin> pinList = new ArrayList<>();
    private final List<Pin> routePinList = new ArrayList<>();
    private boolean showPins = true;
    private boolean placePins = false;

    // Hover information transitions
    private PauseTransition hoverTimer;
    private FadeTransition fadeIn;
    private double mapDiagonal;

    // debugging
    public boolean debugDecimation = false;
    public boolean debugPadding = false;
    private double padding = 0;
    public boolean showFPS = false;

    // FPS tracking
    private long lastFpsCheckTime = System.nanoTime();
    private int frameCounter = 0;
    private int fps = 0;
    private Label fpsLabel;

    // color choice
    private boolean color_epilepsy = false, color_grayscale = false, color_darkmode = false;

    /**
     * Constructs a MapView linked to the specified model.
     *
     * @param model the data model containing map bounds and pathfinding logic
     */
    public MapView(Model model, String name) {
        this.model = model;
        this.stage = new Stage();
        this.transportOption = null;

        initialize(name);
        screenShot();
    }

    // MapDiagonal used for dynamically scaling City Names:
    public double getMapDiagonal() {
        Point2D.Float leftTop = new Point2D.Float(model.getMapBound().getMinLon(), model.getMapBound().getMaxLat());
        Point2D.Float rightBottom = new Point2D.Float(model.getMapBound().getMaxLon(), model.getMapBound().getMinLat());


        return DistanceUtil.distance(leftTop, rightBottom);
    }

    /**
     * Loads the FXML layout, initializes the controller, and sets up UI event listeners.
     */
    public void initialize(String name) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/UIv2.fxml"));
            Parent root = fxmlLoader.load();
            controller = fxmlLoader.getController();
            name = name.split(" ")[0];
            name = name.split("-")[0];

            name = name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();

            controller.getUITitleScreen().setText("Map of " + name);
            stage.setScene(new Scene(root));
            stage.setTitle("Map of "+name);

            stage.setOnCloseRequest((WindowEvent event) -> {
                // Create confirmation alert

                if (!Controller.isObjectFileDone()) {

                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Object file not created");
                    alert.setHeaderText("The object file is still being generated");
                    alert.setContentText("If you close the program, the object file may be corrupt");

                    // Custom buttons
                    ButtonType buttonYes = new ButtonType("Exit");
                    ButtonType buttonNo = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

                    alert.getButtonTypes().setAll(buttonYes, buttonNo);

                    // Show and wait for response
                    alert.showAndWait().ifPresent(response -> {
                        if (response == buttonNo) {
                            event.consume();
                        }
                    });
                }
            });

            //Color Logic Start:
            randomColorBoolean.bind(controller.getRandomColor().selectedProperty());
            darkModeBoolean.bind(controller.getDarkMode().selectedProperty());
            grayScaleBoolean.bind(controller.getGrayScale().selectedProperty());

            controller.getRandomColor().selectedProperty().addListener((obs, was, isNow) -> {
                redraw();
            });
            controller.getDarkMode().selectedProperty().addListener((obs, was, isNow) -> {
                redraw();
            });
            controller.getGrayScale().selectedProperty().addListener((obs, was, isNow) -> {
                redraw();
            });
            //Color Logic End:

            // Left pane hover to adjust opacity
            controller.getLeftPane().setOnMouseEntered(e -> controller.getLeftPane().setOpacity(0.9));
            controller.getLeftPane().setOnMouseExited(e -> controller.getLeftPane().setOpacity(0.5));

            // Left pane hide button functionality
            controller.getHideLeftPane().selectedProperty().addListener((obs, was, isSelected) -> {
                controller.getLeftPane().setVisible(!isSelected);
                controller.getLeftPane().setManaged(!isSelected);
            });

            // Right pane hide button functionality
            controller.getShowDirectionsPane().setOnAction(e -> {
                boolean nextVisible = !controller.getDirectionsPane().isVisible();
                controller.getDirectionsPane().setVisible(nextVisible);
                controller.getDirectionsPane().setManaged(nextVisible);
                if (nextVisible) controller.getDirectionsPane().toFront();
            });

            // Skift tekst baseret på om pane’en er synlig
            controller.getShowDirectionsPane().textProperty().bind(
                    javafx.beans.binding.Bindings.when(controller.getDirectionsPane().visibleProperty())
                            .then("Skjul Højre Panel")
                            .otherwise("Vis Højre Panel")
            );

            // Canvas click events for pin placement
            controller.getMapCanvas().setOnMouseClicked(e -> {
                System.out.println("Clicked");
                if (placePins) {
                    Point2D.Float geo = canvasToLatLon(e.getX(), e.getY());
                    pinList.add(new Pin(randomColor(), geo, gc, this));
                    System.out.println("added");
                    redraw();
                }
            });

            //Pin Logic Start:
            controller.getHidePins().selectedProperty().addListener((obs, was, hide) -> {
                showPins = !hide;
                redraw();
            });
            controller.getDeletePins().setOnAction(e -> {
                pinList.clear();
                redraw();
            });
            controller.getDeleteLastPin().setOnAction(e -> {
                if (!pinList.isEmpty()) {
                    pinList.remove(pinList.size() - 1);
                    redraw();
                }
            });
            controller.getPlacePins().selectedProperty().addListener((obs, was, place) -> {
                placePins = place;
                controller.getMapCanvas().setCursor(place ? Cursor.CROSSHAIR : Cursor.DEFAULT);
            });
            // Pin Logic End:

            // Route button click to trigger pathfinding
            controller.getFindRoute().setOnAction(e -> {
                controller.getShowDirectionsPane().fire();
                findRoute();
                ListView<String> directions = controller.getStringListView();
                String[] cutDirections = stringCutter(routeInfo(finalPath));
                for (String cut : cutDirections) {
                    directions.getItems().add(cut);
                }
            });

            controller.getAddViaRoute().setOnAction(e -> {
                Map.Entry<Integer, VBox> entry = controller.createViaAddressBox();
                if (entry != null) {
                    createViaAddress(entry);
                }

            });

            controller.getDeleteViaRoute().setOnAction(e -> {
                int id = controller.deleteViaAddress();

                if (id != -1) {
                    removeViaAddress(id);
                }

            });

            // Ensure only one transport mode is selected at a time
            CheckMenuItem bike = controller.getTransportModeBicycle();
            CheckMenuItem walk = controller.getTransportModeWalking();
            CheckMenuItem car = controller.getTransportModeCar();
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

            // Hover label setup for displaying nearest road name
            hoverTimer = new PauseTransition(Duration.seconds(1));
            fadeIn = new FadeTransition(Duration.millis(300), controller.getHoverInfoLabel());
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            controller.getMapCanvas().setOnMouseMoved(e -> handleHover(e.getX(), e.getY()));


            //Debugging:
            controller.getDebugViewMargin().selectedProperty().addListener((obs, was, isNow) -> setDebugPadding(isNow));
            controller.getDebugFullGeometry().selectedProperty().addListener((obs, was, isNow) -> setDebugDecimation(isNow));
            controller.getShowFPS().selectedProperty().addListener((obs, was, isNow) -> setShowFPS(isNow));


            //Color Listeners Start:
            controller.getRandomColor().selectedProperty().addListener((obs, was, place) -> {
                color_epilepsy = place;
                redraw();
            });

            controller.getGrayScale().selectedProperty().addListener((obs, was, place) -> {
                color_grayscale = place;
                redraw();
            });

            controller.getDarkMode().selectedProperty().addListener((obs, was, place) -> {
                color_darkmode = place;
                redraw();
            });
            // Color Listerners End:


            //application icon
            stage.getIcons().add(new Image(getClass().getResource("/img/glorp_app_icon.png").toExternalForm()));


        } catch (
                IOException e) {
            throw new RuntimeException("Failed to load UI layout", e);
        }
    }

    /**
     * Sets up the graphics context, binds canvas size listeners, and performs initial draw.
     */
    public void setUpApplication() {
        gc = controller.getMapCanvas().getGraphicsContext2D();
        ui = new UI(controller, model);

        controller.getMapCanvas().widthProperty().bind(controller.getMapCanvasPane().widthProperty());
        controller.getMapCanvas().heightProperty().bind(controller.getMapCanvasPane().heightProperty());

        //redraw on resize
        controller.getMapCanvas().widthProperty().addListener(e -> redraw());
        controller.getMapCanvas().heightProperty().addListener(e -> redraw());

        //draw once
        gc.setFill(waterColor);
        redraw();
    }

    /**
     * Displays the view by initializing zoom level and showing the stage.
     */
    public void start() {
        initializeZoomLevel(model.getMapBound());
        setUpApplication();
        mapDiagonal = getMapDiagonal();
        System.out.println("Map Diagonal: " + mapDiagonal);
        stage.show();
        startFpsTimer();
    }

    /**
     * Computes the initial zoom level based on the provided map boundary.
     *
     * @param bound the geographic boundary of the map
     */
    public void initializeZoomLevel(Bound bound) {
        initialZoomLevel = DistanceUtil.distance(
                -bound.getMinLat(), bound.getMinLon() / 0.56,
                -bound.getMinLat(), bound.getMaxLon() / 0.56
        );
    }

    /**
     * Takes a screenshot when the stage is first shown and saves it as a center-cropped icon.
     */
    public void screenShot() {
        stage.setOnShown(evt -> {
            waterColor = Color.TRANSPARENT;
            redraw();
            Canvas c = controller.getMapCanvas();
            double size = Math.min(c.getWidth(), c.getHeight());
            double x = (c.getWidth() - size) / 2;
            double y = (c.getHeight() - size) / 2;
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT); // Makes the background transparent
            params.setViewport(new Rectangle2D(x, y, size, size));
            WritableImage img = new WritableImage((int) size, (int) size);
            c.snapshot(params, img);
            File dir = new File("./mapIcons");
            dir.mkdirs();
            try {
                ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png",
                        new File(dir, model.getFilename() + ".png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
            waterColor = Color.web("#aad3df", 1);
            redraw();
        });
    }

    /**
     * Redraws the map, including all map layers, route, and pins.
     */
    public void redraw() {
        Canvas c = controller.getMapCanvas();
        if (c.getWidth() <= 0 || c.getHeight() <= 0) return;
        gc.setTransform(new Affine());
        gc.setFill(chooseColorEffect(waterColor));
        gc.fillRect(0, 0, c.getWidth(), c.getHeight());
        gc.setTransform(trans);
        gc.setLineWidth(1 / Math.sqrt(trans.determinant()));
        int currentZoom = getZoomLevel(getCurrentZoom(totalZoomFactor));
        System.out.println(currentZoom);

        for (ElementTypes elementType : ElementTypes.values()) {

            if (elementType.layer > currentZoom || model.getWayMap().get(elementType) == null)
                continue;

            KDTree<Way> kdTree = model.getWayMap().get(elementType);

            double scaleFactor = 1 / Math.sqrt(trans.determinant());

            double minPixelWidth = (getPixelsPerMeter() * scaleFactor) * elementType.width;

            gc.setLineWidth(Math.max(elementType.width * scaleFactor * 0.7, minPixelWidth));

            gc.setFill(chooseColorEffect(elementType.color));
            gc.setStroke(chooseColorEffect(elementType.color));

            List<Way> visibleWays = kdTree.rangeSearch(getCurrentBound());
            for (Way way : visibleWays) {
                way.draw(gc, model.getMapBound(), elementType, debugDecimation ? 1 : nodeDecimationInterval);
            }

        }

        if (route != null) {
            List<Road> roadList = new ArrayList<>(route); // To get size and index
            int total = roadList.size();

            for (int i = 0; i < total; i++) {
                Road road = roadList.get(i);

                double t = (double) i / Math.max(total - 1, 1);
                double hue = 120 * t;
                Color color = Color.hsb(hue + 120, 0.5, 1);

                gc.setStroke(color);
                double scaleFactor = 1 / Math.sqrt(trans.determinant());

                double minPixelWidth = (getPixelsPerMeter() * scaleFactor) * ElementTypes.ROUTE.width;

                gc.setLineWidth(Math.max(ElementTypes.ROUTE.width * scaleFactor * 0.7, minPixelWidth));
                road.draw(gc, model.getMapBound(), ElementTypes.ROUTE);
            }
        }

        for (Pin pin : pinList) {
            pin.drawPin();
        }

        Bound current = getCurrentBound();
        Point2D.Float topLeft = new Point2D.Float(current.getMinLon(), current.getMaxLat());
        Point2D.Float bottomRight = new Point2D.Float(current.getMaxLon(), current.getMinLat());
        double visibleDiagonal = DistanceUtil.distance(topLeft, bottomRight);

        for (ElementTypes type : ElementTypes.values()) {

            if (!type.name().startsWith("PLACE_")) {
                continue;
            }

            if (type.layer > currentZoom || model.getPlaceMap().get(type) == null)
                continue;


            List<Place> visiblePlaces = model.getPlaceMap().get(type).rangeSearch(getCurrentBound());
            double scaleFactor = 1 / totalZoomFactor;


            for (Place place : visiblePlaces) {
                place.draw(geoLocationToCanvas(place), gc, type, scaleFactor, visibleDiagonal);
            }

        }

        for (int i = 0; i < routePinList.size(); i++) {
            if (i + 1 == routePinList.size()) {
                routePinList.get(i).drawFlag();
            } else {
                routePinList.get(i).drawPin();
            }
        }

        ui.drawZoomIndicator(getCurrentZoom(totalZoomFactor));
        drawFps();

    }

    private Color chooseColorEffect(Color color) {
        if (color_epilepsy) color = randomColor();
        if (color_grayscale) color = color.grayscale();
        if (color_darkmode) color = color.darker();

        return color;
    }

    public double getPixelsPerMeter() {
        Bound currentBounds = getCurrentBound();

        double widthMeters = DistanceUtil.distance(
                currentBounds.getMinLat(), currentBounds.getMinLon(),
                currentBounds.getMinLat(), currentBounds.getMaxLon()
        );

        // Calculate pixels per meter
        return controller.getMapCanvas().getWidth() / (widthMeters * 1000);
    }

    /**
     * Pans the map by the given offsets.
     *
     * @param dx horizontal shift in pixels
     * @param dy vertical shift in pixels
     */
    public void pan(double dx, double dy) {
        trans.prependTranslation(dx, dy);
        redraw();
    }

    /**
     * Zooms the map around the specified pivot point.
     *
     * @param zoomFactor zoom multiplier
     * @param mouseX     pivot x-coordinate on the canvas
     * @param mouseY     pivot y-coordinate on the canvas
     */
    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        try {
            double tempTotal = totalZoomFactor * zoomFactor;
            int level = getZoomLevel(getCurrentZoom(tempTotal));
            if (level >= 20 || level <= 8) return;
            totalZoomFactor = tempTotal;
            javafx.geometry.Point2D pivot = controller.getMapCanvas()
                    .getLocalToParentTransform()
                    .inverseTransform(mouseX, mouseY);
            trans.prependTranslation(-pivot.getX(), -pivot.getY());
            trans.prependScale(zoomFactor, zoomFactor);
            trans.prependTranslation(pivot.getX(), pivot.getY());
            redraw();
        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    /**
     * Returns the geographic boundary currently visible in the viewport.
     *
     * @return the visible geographic Bound
     */
    public Bound getCurrentBound() {
        padding = debugPadding ? 150 : 0;
        double px = Math.min(padding, controller.getMapCanvas().getWidth() / 2);
        double py = Math.min(padding, controller.getMapCanvas().getHeight() / 2);
        Point2D.Float topLeft = canvasToLatLon(px, py);
        Point2D.Float bottomRight = canvasToLatLon(
                controller.getMapCanvas().getWidth() - px,
                controller.getMapCanvas().getHeight() - py);
        Bound screenBound = new Bound();
        screenBound.setLat(topLeft.y);
        screenBound.setLat(bottomRight.y);
        screenBound.setLon(topLeft.x);
        screenBound.setLon(bottomRight.x);

        return screenBound;
    }

    /**
     * Converts canvas coordinates to geographic coordinates (longitude, latitude).
     *
     * @param canvasX x-coordinate on the canvas
     * @param canvasY y-coordinate on the canvas
     * @return a Point2D.Float containing (longitude, latitude)
     */
    public Point2D.Float canvasToLatLon(double canvasX, double canvasY) {
        try {
            javafx.geometry.Point2D base = trans.inverseTransform(canvasX, canvasY);
            double w = controller.getMapCanvas().getWidth();
            double h = controller.getMapCanvas().getHeight();
            Bound mb = model.getMapBound();
            double scaleX = w / (mb.getMaxLon() - mb.getMinLon());
            double scaleY = h / (mb.getMaxLat() - mb.getMinLat());
            double scale = Math.min(scaleX, scaleY);
            double offsetX = (w - (mb.getMaxLon() - mb.getMinLon()) * scale) / 2;
            double offsetY = (h - (mb.getMaxLat() - mb.getMinLat()) * scale) / 2;
            float lon = (float) (mb.getMaxLon() - (base.getX() - offsetX) / scale);
            float lat = (float) (mb.getMinLat() + (base.getY() - offsetY) / scale);
            return new Point2D.Float(lon, lat);
        } catch (NonInvertibleTransformException e) {
            System.err.println("Transform failed: " + e.getMessage());
            return new Point2D.Float();
        }
    }

    /**
     * Returns the current zoom scale in map coordinate units.
     *
     * @param totalZoomFactor the combined zoom multiplier
     * @return the zoom scale in map units
     */
    public double getCurrentZoom(double totalZoomFactor) {
        return initialZoomLevel / totalZoomFactor;
    }

    /**
     * Converts geographic coordinates to canvas positions.
     *
     * @param geoPoint geographic point (longitude, latitude)
     * @return canvas coordinates
     */
    public Point2D.Float geoLocationToCanvas(Point2D.Float geoPoint) {
        double w = controller.getMapCanvas().getWidth();
        double h = controller.getMapCanvas().getHeight();
        Bound mb = model.getMapBound();
        double scaleX = w / (mb.getMaxLon() - mb.getMinLon());
        double scaleY = h / (mb.getMaxLat() - mb.getMinLat());
        double scale = Math.min(scaleX, scaleY);
        double offsetX = (w - (mb.getMaxLon() - mb.getMinLon()) * scale) / 2;
        double offsetY = (h - (mb.getMaxLat() - mb.getMinLat()) * scale) / 2;
        float x = (float) (offsetX + (mb.getMaxLon() - geoPoint.x) * scale);
        float y = (float) (offsetY + (geoPoint.y - mb.getMinLat()) * scale);
        return new Point2D.Float(x, y);
    }

    /**
     * Converts the current zoom scale to an OSM zoom level and adjusts node decimation.
     *
     * @param currentZoomLevel the zoom scale in map units
     * @return the corresponding OSM zoom level (8-20)
     */
    public int getZoomLevel(double currentZoomLevel) {
        if (currentZoomLevel <= 0.01) return 20;
        if (currentZoomLevel <= 0.5) return 19;
        if (currentZoomLevel <= 1) return 18;
        if (currentZoomLevel <= 2) {
            nodeDecimationInterval = 1;
            return 17;
        }
        if (currentZoomLevel <= 5) {
            nodeDecimationInterval = 1;
            return 16;
        }
        if (currentZoomLevel <= 10) {
            nodeDecimationInterval = 3;
            return 15;
        }
        if (currentZoomLevel <= 25) {
            nodeDecimationInterval = 5;
            return 14;
        }
        if (currentZoomLevel <= 50) {
            nodeDecimationInterval = 10;
            return 13;
        }
        if (currentZoomLevel <= 100) {
            nodeDecimationInterval = 50;
            return 12;
        }
        if (currentZoomLevel <= 200) {
            nodeDecimationInterval = 75;
            return 11;
        }
        if (currentZoomLevel <= 400) return 10;
        if (currentZoomLevel <= 800) return 9;
        return 8;
    }

    private void setDebugPadding(boolean value) {
        debugPadding = value;
        redraw();
    }

    private void setDebugDecimation(boolean value) {
        debugDecimation = value;
        redraw();
    }

    private void setShowFPS(boolean value) {
        showFPS = value;
        redraw();
    }

    /**
     * Generates a random JavaFX color for pins.
     *
     * @return a new Color instance
     */
    public Color randomColor() {
        return Color.rgb(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
    }

    /**
     * Returns the underlying canvas used for drawing the map.
     *
     * @return the map Canvas
     */
    public Canvas getMapCanvas() {
        return controller.getMapCanvas();
    }

    /**
     * Returns the current total zoom factor.
     *
     * @return the zoom multiplier
     */
    public double getTotalZoomFactor() {
        return totalZoomFactor;
    }

    /**
     * Finds and draws a route between two addresses. Defaults to CAR if none selected.
     */
    public void findRoute() {
        System.out.println("Finding route ...");
        Address[] addressFromTo = ui.getAddresses();
        if (addressFromTo[0] == null || addressFromTo[1] == null) return;

        clearRoutePins();
        placeRoutePins(addressFromTo);


        if (transportOption == null) {
            transportOption = TransportOption.CAR;
        }

        Pathfinder pathfinder;

        if (addressFromTo.length > 2) {
            Address[][] newAdd = subAdd(addressFromTo);
            List<Road> path = new LinkedList<>();

            for (int i = 0; i < newAdd.length; i++) {
                pathfinder = model.pathfind(newAdd[i], transportOption);
                for (int j = pathfinder.pathTo().size(); j > 0; j--) {
                    path.add(pathfinder.pathTo().get(j - 1));
                }
            }

            drawRoute(flip(path));
            finalPath = flip(path);

        } else {
            pathfinder = model.pathfind(addressFromTo, transportOption);

            drawRoute(pathfinder.pathTo());
            finalPath = pathfinder.pathTo();
        }
    }

    private void placeRoutePins(Address[] addresses) {
        for(Address address : addresses){
            Point2D.Float startPoint = new Point2D.Float((float) address.getX(), (float) address.getY());
            routePinList.add(new Pin(Color.hsb(240, 0.5, 1), startPoint, gc, this));
        }
    }

    private void clearRoutePins() {
        routePinList.clear();
    }

    /**
     * Sets the computed route for display and redraws the map.
     *
     * @param iterator the sequence of Road segments representing the route
     */
    public void drawRoute(List<Road> iterator) {
        route = iterator;
        if (route == null) System.out.println("No route found");
        redraw();
    }


    /**
     * Handles hover events to show the nearest road name after a delay.
     *
     * @param x the cursor's x-coordinate on the canvas
     * @param y the cursor's y-coordinate on the canvas
     */
    private void handleHover(double x, double y) {
        hoverTimer.stop();
        Label lbl = controller.getHoverInfoLabel();
        lbl.setVisible(false);
        hoverTimer.setOnFinished(ev -> {
            Point2D.Float geo = canvasToLatLon(x, y);
            String name = model.getNearestRoadName(geo);
            System.out.println(name);
            if (name != null) {
                lbl.setText("Road: " + name);
                double lx = x + 15;
                double ly = y - 25;
                if (lx + lbl.getWidth() > controller.getMapCanvas().getWidth())
                    lx = x - lbl.getWidth() - 15;
                if (ly < 0) ly = 5;
                lbl.setLayoutX(lx);
                lbl.setLayoutY(ly);
                lbl.setOpacity(0);
                lbl.setVisible(true);
                fadeIn.playFromStart();
            }
        });
        hoverTimer.playFromStart();
    }

    private Address[][] subAdd(Address[] addresses) {
        Address[][] newAdd = new Address[addresses.length - 1][2];

        for (int i = 0; i < addresses.length - 1; i++) {
            newAdd[i][0] = addresses[i];
            newAdd[i][1] = addresses[i + 1];
        }

        return newAdd;
    }

    public String routeInfo(List<Road> iterator) {
        Stack<Road> path = new Stack<>();
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        double dir = 0.0;
        double curLength = 0.0;

        for (Road r : iterator) {
            path.push(r);
        }

        for (int i = path.size() - 1; i > -1; i--) {
            Road r = path.get(i);

            double x1 = r.coords()[0];
            double y1 = r.coords()[1];

            double x2 = r.coords()[r.coords().length - 2];
            double y2 = r.coords()[r.coords().length - 1];

            double dx = x2 - x1;
            double dy = y2 - y1;

            double angleRadians = Math.atan2(dy, dx);

            double angleDegrees = Math.toDegrees(angleRadians);

            if (angleDegrees < 0) {
                angleDegrees += 360;
            }

            double diff = dir - angleDegrees;
            diff = ((diff + 180) % 360) - 180;

            if (first) {
                curLength += r.getLength();
            } else if (Math.abs(diff) < 30) {
                curLength += r.getLength();
            } else if (diff > 0) {
                curLength += r.getLength();
                sb.append(String.format("Turn left after %.1f km._", curLength));
                curLength = 0.0;
            } else {
                curLength += r.getLength();
                sb.append(String.format("Turn right after %.1f km._", curLength));
                curLength = 0.0;
            }

            if (first) first = false;

            dir = angleDegrees;
        }

        return sb.toString();
    }

    private String[] stringCutter(String input) {
        return input.split("_");
    }

    private AnimationTimer fpsTimer;
    private long lastFpsTime = 0;
    private int renderedFrames = 0;
    private int realFps = 0;

    public void startFpsTimer() {
        fpsTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                renderedFrames++;
                if (lastFpsTime == 0) {
                    lastFpsTime = now;
                } else if (now - lastFpsTime >= 1_000_000_000L) {
                    realFps = renderedFrames;
                    renderedFrames = 0;
                    lastFpsTime = now;
                }
            }
        };
        fpsTimer.start();
    }

    private void drawFps() {
        if (fpsLabel == null) {
            fpsLabel = new Label();
            fpsLabel.setTextFill(Color.BLACK);
            fpsLabel.setStyle("-fx-font-size: 14px; -fx-background-color: rgba(255,255,255,0.7);");
            fpsLabel.setLayoutX(10);
            fpsLabel.setLayoutY(10);
            fpsLabel.setMouseTransparent(true);
        }

        fpsLabel.setText("FPS: " + realFps);

        if (showFPS && !controller.getMapCanvasPane().getChildren().contains(fpsLabel)) {
            controller.getMapCanvasPane().getChildren().add(fpsLabel);
        } else if (!showFPS) {
            controller.getMapCanvasPane().getChildren().remove(fpsLabel);
        }
    }

    public void createViaAddress(Map.Entry<Integer, VBox> viaAddress) {
        ui.createViaAddress(viaAddress);
    }

    public void removeViaAddress(int id) {
        ui.removeViaAddress(id);
    }

    private List<Road> flip (List<Road> roads) {
        LinkedList<Road> flipped = new LinkedList<>();
        for (Road r : roads) flipped.addFirst(r);
        return flipped;
    }
}