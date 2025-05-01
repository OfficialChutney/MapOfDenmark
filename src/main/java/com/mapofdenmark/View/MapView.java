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

import static com.mapofdenmark.View.MapUtil.canvasToLatLon;
import static com.mapofdenmark.View.MapUtil.geoLocationToCanvas;

/**
 * View component responsible for rendering and interacting with a map of Denmark.
 * Supports panning, zooming, route finding, pins, color-modes, and hover information.
 */
public class MapView {

    // Transform and graphics context
    private Affine trans;
    private GraphicsContext gc;
    private Bound mapBound;

    // UI controller and stage
    private Stage stage;
    private UI ui;
    private View view;
    private Canvas mapCanvas;
    private UIController uiController;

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

    // Pins

    private boolean showPins = true;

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
    private Label fpsLabel;

    // color choice
    private boolean color_darkmode = false;
    private boolean color_grayscale = false;
    private boolean color_epilepsy = false;

    private String hoverRoadName = null;


    public MapView(Bound mapBound, View view) {
        this.view = view;
        this.mapBound = mapBound;
        this.stage = new Stage();
        this.transportOption = null;
        uiController = view.getUiController();
    }

    // MapDiagonal used for dynamically scaling City Names:
    public double getMapDiagonal() {
        Point2D.Float leftTop = new Point2D.Float(mapBound.getMinLon(), mapBound.getMaxLat());
        Point2D.Float rightBottom = new Point2D.Float(mapBound.getMaxLon(), mapBound.getMinLat());
        return DistanceUtil.distance(leftTop, rightBottom);
    }

    /**
     * Loads the FXML layout, initializes the controller, and sets up UI event listeners.
     */
    public UIController initialize(String name) {
        try {
            ScreenShot.screenShot(this,stage, view.getFileName());
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/UIv2.fxml"));
            Parent root = fxmlLoader.load();
            name = name.split(" ")[0];
            name = name.split("-")[0];

            name = name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();

            stage.setScene(new Scene(root));
            stage.setTitle("Map of "+name);

            stage.setOnCloseRequest((WindowEvent event) -> {

                if (!Controller.isObjectFileDone()) {

                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Object file not created");
                    alert.setHeaderText("The object file is still being generated");
                    alert.setContentText("If you close the program, the object file may be corrupt");

                    ButtonType buttonYes = new ButtonType("Exit");
                    ButtonType buttonNo = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

                    alert.getButtonTypes().setAll(buttonYes, buttonNo);

                    alert.showAndWait().ifPresent(response -> {
                        if (response == buttonNo) {
                            event.consume();
                        }
                    });
                }
            });


            //Color Logic End:





            // Canvas click events for pin placement








            // Hover label setup for displaying nearest road name
            hoverTimer = new PauseTransition(Duration.seconds(1));
            fadeIn = new FadeTransition(Duration.millis(300), view.getUIController().getHoverInfoLabel());
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            //Debugging:




            // Color Listerners End:


            //application icon
            stage.getIcons().add(new Image(getClass().getResource("/img/glorp_app_icon.png").toExternalForm()));
            return fxmlLoader.getController();
        } catch (
                IOException e) {
            throw new RuntimeException("Failed to load UI layout", e);
        }
    }

    /**
     * Sets up the graphics context, binds canvas size listeners, and performs initial draw.
     */
    public void setUpApplication() {
        gc = mapCanvas.getGraphicsContext2D();
        ui = new UI(view.getUIController(), this);



        //redraw on resize
        //draw once
        gc.setFill(waterColor);
        redraw();
    }

    /**
     * Displays the view by initializing zoom level and showing the stage.
     */
    public void start() {
        initializeZoomLevel(mapBound);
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
     * Redraws the map, including all map layers, route, and pins.
     */
    public void redraw(EnumMap<ElementTypes, KDTree<Way>> wayMap, EnumMap<ElementTypes, KDTree<Place>> placeMap, List<Pin> pinList, List<Pin> routePinList) {
        if (mapCanvas.getWidth() <= 0 || mapCanvas.getHeight() <= 0) return;
        gc.setTransform(new Affine());
        gc.setFill(chooseColorEffect(waterColor));
        gc.fillRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());
        gc.setTransform(trans);
        gc.setLineWidth(1 / Math.sqrt(trans.determinant()));
        int currentZoom = getZoomLevel(getCurrentZoom(totalZoomFactor));
        System.out.println(currentZoom);

        for (ElementTypes elementType : ElementTypes.values()) {

            if (elementType.layer > currentZoom || wayMap.get(elementType) == null)
                continue;

            KDTree<Way> kdTree = wayMap.get(elementType);

            gc.setLineWidth(getElementLineWidth(elementType));
            gc.setFill(chooseColorEffect(elementType.color));
            gc.setStroke(chooseColorEffect(elementType.color));

            List<Way> visibleWays = kdTree.rangeSearch(getCurrentBound());
            for (Way way : visibleWays) {
                way.draw(gc, mapBound, elementType, debugDecimation ? 1 : nodeDecimationInterval);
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

                double minPixelWidth = (MapUtil.getPixelsPerMeter(getCurrentBound(), mapCanvas) * scaleFactor) * ElementTypes.ROUTE.width;

                gc.setLineWidth(Math.max(ElementTypes.ROUTE.width * scaleFactor * 0.7, minPixelWidth));
                road.draw(gc, mapBound, ElementTypes.ROUTE);
            }
        }

        for (Pin pin : pinList) {
            pin.drawPin(gc,geoLocationToCanvas(pin.getGeoLocation(),mapBound,mapCanvas), totalZoomFactor);
        }

        Bound current = getCurrentBound();
        Point2D.Float topLeft = new Point2D.Float(current.getMinLon(), current.getMaxLat());
        Point2D.Float bottomRight = new Point2D.Float(current.getMaxLon(), current.getMinLat());
        double visibleDiagonal = DistanceUtil.distance(topLeft, bottomRight);

        for (ElementTypes type : ElementTypes.values()) {

            if (!type.name().startsWith("PLACE_")) {
                continue;
            }

            if (type.layer > currentZoom || placeMap.get(type) == null)
                continue;


            List<Place> visiblePlaces = placeMap.get(type).rangeSearch(getCurrentBound());
            double scaleFactor = 1 / totalZoomFactor;


            for (Place place : visiblePlaces) {
                place.draw(geoLocationToCanvas(place,mapBound,mapCanvas), gc, type, scaleFactor, visibleDiagonal);
            }

        }

        for (int i = 0; i < routePinList.size(); i++) {
            if (i + 1 == routePinList.size()) {
                routePinList.get(i).drawFlag(geoLocationToCanvas(routePinList.get(i).getGeoLocation(),mapBound,mapCanvas));
            } else {
                routePinList.get(i).drawPin(gc,geoLocationToCanvas(routePinList.get(i).getGeoLocation(), totalZoomFactor);
            }
        }

        ui.drawZoomIndicator(getCurrentZoom(totalZoomFactor));
        drawFps();

    }

    private Color chooseColorEffect(Color color) {
        if (color_epilepsy) color = MapUtil.randomColor();
        if (color_grayscale) color = color.grayscale();
        if (color_darkmode) color = color.darker();

        return color;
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
            javafx.geometry.Point2D pivot = mapCanvas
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
        double px = Math.min(padding, mapCanvas.getWidth() / 2);
        double py = Math.min(padding, mapCanvas.getHeight() / 2);
        Point2D.Float topLeft = canvasToLatLon(px, py,mapBound,mapCanvas, trans);
        Point2D.Float bottomRight = canvasToLatLon(
                mapCanvas.getWidth() - px,
                mapCanvas.getHeight() - py,mapBound,mapCanvas, trans);
        Bound screenBound = new Bound();
        screenBound.setLat(topLeft.y);
        screenBound.setLat(bottomRight.y);
        screenBound.setLon(topLeft.x);
        screenBound.setLon(bottomRight.x);

        return screenBound;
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

    public void setDebugPadding(boolean value) {
        debugPadding = value;
    }

    public void setDebugDecimation(boolean value) {
        debugDecimation = value;
    }

    public void setShowFPS(boolean value) {
        showFPS = value;
    }

    /**
     * Returns the underlying canvas used for drawing the map.
     *
     * @return the map Canvas
     */
    public Canvas getMapCanvas() {
        return view.getMapCanvas();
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
                for (Road r : pathfinder.pathTo()) {
                    path.add(r);
                }
            }
            drawRoute(path);
            finalPath = path;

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

        if (showFPS && !uiController.getMapCanvasPane().getChildren().contains(fpsLabel)) {
            uiController.getMapCanvasPane().getChildren().add(fpsLabel);
        } else if (!showFPS) {
            uiController.getMapCanvasPane().getChildren().remove(fpsLabel);
        }
    }

    private double getElementLineWidth(ElementTypes elementType){
        double scaleFactor = 1 / Math.sqrt(trans.determinant());
        double minPixelWidth = (MapUtil.getPixelsPerMeter(getCurrentBound(), mapCanvas) * scaleFactor) * elementType.width;

        return(Math.max(elementType.width * scaleFactor * 0.7, minPixelWidth));
    }

    public void createViaAddress(Map.Entry<Integer, VBox> viaAddress) {
        ui.createViaAddress(viaAddress);
    }

    public void removeViaAddress(int id) {
        ui.removeViaAddress(id);
    }

    public void setColor_darkmode(boolean color_darkmode) {
        this.color_darkmode = color_darkmode;
    }

    public void setColor_grayscale(boolean color_grayscale) {
        this.color_grayscale = color_grayscale;
    }

    public void setColor_epilepsy(boolean color_epilepsy) {
        this.color_epilepsy = color_epilepsy;
    }
    public Color getWaterColor(){
        return waterColor;
    }
    public void setWaterColor(Color color){
        waterColor = color;
    }


    /**
     * Handles hover events to show the nearest road name after a delay.
     *
     * @param x the cursor's x-coordinate on the canvas
     * @param y the cursor's y-coordinate on the canvas
     */
    public void handleHover(double x, double y, Label lbl) {
        hoverTimer.stop();
        lbl.setVisible(false);
        hoverTimer.setOnFinished(ev -> {
            view.requestHoverRoadName(canvasToLatLon(x, y, mapBound, mapCanvas, trans));
            if (hoverRoadName != null) {
                lbl.setText("Road: " + hoverRoadName);
                double lx = x + 15;
                double ly = y - 25;
                if (lx + lbl.getWidth() > mapCanvas.getWidth())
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

    public void setHoverRoadName(String roadName) {
        hoverRoadName = roadName;
    }

    public void setTrans(Affine trans) {
        this.trans = trans;
    }

    public void setMapCanvas(Canvas mapCanvas) {
        this.mapCanvas = mapCanvas;
    }

    public void setShowPins(boolean showPins) {
        this.showPins = showPins;
    }

    public void addEventToSearchBar(SearchBar bar) {
        view.addEventToSearchBar(bar);
    }

}