package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Dijkstra.GraphADT.Road;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Elements.ElementTypes;
import com.mapofdenmark.Model.Elements.Place;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Controller.UIControllers.MapViewController;
import com.mapofdenmark.Utility.MapUtil;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

import java.util.*;
import java.awt.geom.Point2D;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.mapofdenmark.Utility.MapUtil.canvasToLatLon;
import static com.mapofdenmark.Utility.MapUtil.geoLocationToCanvas;

/**
 * Renders and manages user interaction for the Denmark map display.
 * <p>
 * Loads UI layout, draws geographic data layers (roads, places, routes, pins),
 * and handles pan/zoom, hover labels, and debug overlays.
 * </p>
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

    // Zoom settings
    private double initialZoomLevel;
    private double totalZoomFactor = 1.0;
    private int nodeDecimationInterval = 20;

    // Color management
    private Color waterColor = Color.TRANSPARENT;

    private boolean showPins = true;

    // Hover information transitions
    private PauseTransition hoverTimer;
    private FadeTransition fadeIn;
    private double mapDiagonal;

    // debugging
    public boolean debugDecimation = false;
    public boolean debugPadding = false;
    private double padding = 0;
    private boolean djikstraDrawing = false;
    public boolean showFPS = false;

    // FPS tracking
    private Label fpsLabel;

    // color choice
    private boolean color_darkmode = false;
    private boolean color_grayscale = false;
    private boolean color_epilepsy = false;

    private String hoverElementName = null;


    public MapView(Bound mapBound, View view) {
        this.view = view;
        this.mapBound = mapBound;
        this.stage = new Stage();
    }

    /**
     * Calculates the map's diagonal distance in kilometers.
     * <p>
     * Used to adjust label scaling based on the map extent.
     * </p>
     */
    public double getMapDiagonal() {
        Point2D.Float leftTop = new Point2D.Float(mapBound.getMinLon(), mapBound.getMaxLat());
        Point2D.Float rightBottom = new Point2D.Float(mapBound.getMaxLon(), mapBound.getMinLat());
        return DistanceUtil.distance(leftTop, rightBottom);
    }

    /**
     * Loads the main map UI from FXML and configures window close behavior.
     *
     * @return the {@link MapViewController} managing UI controls
     */
    public MapViewController initialize() {
        try {
            ScreenShot.screenShot(this, stage, view.getFileName());
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/UIv2.fxml"));
            Parent root = fxmlLoader.load();
            stage.setScene(new Scene(root));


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

            //application icon
            stage.getIcons().add(new Image(getClass().getResource("/img/glorp_app_icon.png").toExternalForm()));
            return fxmlLoader.getController();
        } catch (
                IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Prepares graphics context, hover animations, and window title.
     */
    public void setUpApplication(String name) {
        gc = mapCanvas.getGraphicsContext2D();
        ui = new UI(view.getUIController(), this);
        setupHoverFade();
        setupName(name);
        gc.setFill(waterColor);
    }

    /**
     * Configures hover-label fade-in after a short delay.
     */
    public void setupHoverFade() {
        // Hover label setup for displaying nearest road name
        hoverTimer = new PauseTransition(Duration.seconds(1));
        fadeIn = new FadeTransition(Duration.millis(300), view.getUIController().getHoverInfoLabel());
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
    }

    /**
     * Normalizes and sets the window title based on the map file name.
     * @param name raw map name (e.g., 'denmark.osm')
     */
    public void setupName(String name) {
        name = name.split(" ")[0];
        name = name.split("-")[0];
        name = name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
        stage.setTitle("Map of " + name);
        view.getUIController().getUITitleScreen().setText("Map of " + name);
    }

    /**
     * Displays the map window, initializes zoom, and starts FPS tracking.
     */
    public void start(String name) {
        initializeZoomLevel(mapBound);
        setUpApplication(name);
        mapDiagonal = getMapDiagonal();
        System.out.println("Map Diagonal: " + mapDiagonal);
        stage.show();
        startFpsTimer();
    }

    /**
     * Computes a base zoom scale so the full map fits within the canvas dimensions.
     */
    public void initializeZoomLevel(Bound bound) {
        initialZoomLevel = DistanceUtil.distance(
                -bound.getMinLat(), bound.getMinLon() / 0.56,
                -bound.getMinLat(), bound.getMaxLon() / 0.56
        );
    }

    /**
     * Renders roads, places, routes, and pins for the visible geographic bound.
     */
    public void redraw(EnumMap<ElementTypes, KDTree<Way>> wayMap, EnumMap<ElementTypes, KDTree<Place>> placeMap, List<Pin> pinList, List<Pin> routePinList, List<Road> route, Bound bound) {
        if (mapCanvas.getWidth() <= 0 || mapCanvas.getHeight() <= 0 || djikstraDrawing) return;
        if (bound == null) {
            bound = getCurrentBound();
        } else {
            zoomToBoundAnimated(bound, new Duration(500));
            bound = getCurrentBound();
        }


        gc.setTransform(new Affine());
        gc.setFill(chooseColorEffect(waterColor));
        gc.fillRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());
        gc.setTransform(trans);
        gc.setLineWidth(1 / Math.sqrt(trans.determinant()));
        int currentZoom = getZoomLevel(getCurrentZoom(totalZoomFactor));
        System.out.println(currentZoom);

        for (ElementTypes elementType : ElementTypes.values()) {

            if (elementType.LAYER > currentZoom || wayMap.get(elementType) == null)
                continue;

            KDTree<Way> kdTree = wayMap.get(elementType);

            gc.setLineWidth(getElementLineWidth(elementType, bound));
            gc.setFill(chooseColorEffect(elementType.COLOR));
            gc.setStroke(chooseColorEffect(elementType.COLOR));

            List<Way> visibleWays = kdTree.rangeSearch(bound);
            for (Way way : visibleWays) {
                way.draw(gc, mapBound, elementType, debugDecimation ? 1 : nodeDecimationInterval);
            }

        }


        if (route != null && !djikstraDrawing) {

            List<Road> roadList = new ArrayList<>(route); // To get size and index
            int total = roadList.size();

            for (int i = 0; i < total; i++) {
                Road road = roadList.get(i);

                double t = (double) i / Math.max(total - 1, 1);
                double hue = 120 * t;
                Color color = Color.hsb(hue + 120, 0.5, 1);

                gc.setStroke(color);
                double scaleFactor = 1 / Math.sqrt(trans.determinant());

                double minPixelWidth = (MapUtil.getPixelsPerMeter(bound, mapCanvas) * scaleFactor) * ElementTypes.ROUTE.WIDTH;

                gc.setLineWidth(Math.max(ElementTypes.ROUTE.WIDTH * scaleFactor * 0.7, minPixelWidth));
                road.draw(gc, mapBound, ElementTypes.ROUTE);
            }
        }


        if (showPins) {
            for (Pin pin : pinList) {
                pin.drawPin(gc, geoLocationToCanvas(pin, mapBound, mapCanvas), totalZoomFactor);
            }
        }


        Point2D.Float topLeft = new Point2D.Float(bound.getMinLon(), bound.getMaxLat());
        Point2D.Float bottomRight = new Point2D.Float(bound.getMaxLon(), bound.getMinLat());
        double visibleDiagonal = DistanceUtil.distance(topLeft, bottomRight);

        for (ElementTypes type : ElementTypes.values()) {

            if (!type.name().startsWith("PLACE_")) {
                continue;
            }

            if (type.LAYER > currentZoom || placeMap.get(type) == null)
                continue;


            List<Place> visiblePlaces = placeMap.get(type).rangeSearch(bound);
            double scaleFactor = 1 / totalZoomFactor;


            for (Place place : visiblePlaces) {
                place.draw(geoLocationToCanvas(place, mapBound, mapCanvas), gc, type, scaleFactor, visibleDiagonal);
            }

        }

        for (int i = 0; i < routePinList.size(); i++) {
            if (i + 1 == routePinList.size()) {
                routePinList.get(i).drawFlag(gc, geoLocationToCanvas(routePinList.get(i), mapBound, mapCanvas), totalZoomFactor);
            } else {
                routePinList.get(i).drawPin(gc, geoLocationToCanvas(routePinList.get(i), mapBound, mapCanvas), totalZoomFactor);
            }
        }

        ui.drawZoomIndicator(getCurrentZoom(totalZoomFactor));

        drawFps();
        if(debugPadding) drawViewBound();
    }

    private Color chooseColorEffect(Color color) {
        if (color_epilepsy) color = MapUtil.randomColor();
        if (color_grayscale) color = color.grayscale();
        if (color_darkmode) color = color.darker();

        return color;
    }


    /**
     * Shifts the map by dx,dy pixels.
     *
     * @param dx horizontal shift in pixels
     * @param dy vertical shift in pixels
     */
    public void pan(double dx, double dy) {
        if(djikstraDrawing) return;
        trans.prependTranslation(dx, dy);
    }

    /**
     * Zooms in or out around the given pivot point on the canvas.
     *
     * @param zoomFactor zoom multiplier
     * @param mouseX     pivot x-coordinate on the canvas
     * @param mouseY     pivot y-coordinate on the canvas
     */
    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        if(djikstraDrawing) return;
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
        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    /**
     * Determines which geographic area is currently visible on-screen.
     *
     * @return the geographic area currently visible on-screen
     */
    public Bound getCurrentBound() {
        padding = debugPadding ? 150 : 0;
        double px = Math.min(padding, mapCanvas.getWidth() / 2);
        double py = Math.min(padding, mapCanvas.getHeight() / 2);
        Point2D.Float topLeft = canvasToLatLon(px, py, mapBound, mapCanvas, trans);
        Point2D.Float bottomRight = canvasToLatLon(
                mapCanvas.getWidth() - px,
                mapCanvas.getHeight() - py, mapBound, mapCanvas, trans);
        Bound screenBound = new Bound();
        screenBound.setLat(topLeft.y);
        screenBound.setLat(bottomRight.y);
        screenBound.setLon(topLeft.x);
        screenBound.setLon(bottomRight.x);

        return screenBound;
    }

    /**
     * Converts the current total zoom multiplier to map-scale units.
     *
     * @param totalZoomFactor the combined zoom multiplier
     * @return the zoom scale in map units
     */
    public double getCurrentZoom(double totalZoomFactor) {
        return initialZoomLevel / totalZoomFactor;
    }

    /**
     * Maps a scale value to an approximate OSM zoom level (8–20).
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

    private void drawViewBound(){
        if (!debugPadding) return;

        double screenWidth = mapCanvas.getWidth();
        double screenHeight = mapCanvas.getHeight();
        double innerWidth = screenWidth - 2 * padding;
        double innerHeight = screenHeight - 2 * padding;

        gc.save();
        gc.setTransform(new Affine());
        gc.setStroke(Color.web("#e03641",0.5));
        gc.setLineWidth(2.0);
        gc.setLineDashes(5);
        gc.strokeRect(padding, padding, innerWidth, innerHeight);
        gc.restore();
    }

    public Canvas getMapCanvas() {
        return view.getMapCanvas();
    }

    public double getTotalZoomFactor() {
        return totalZoomFactor;
    }

    /**
     * Walks through the list of road segments in reverse order,
     * grouping straight sections together and inserting “Turn left/right after X” messages.
     *
     * @param iterator the list of roads making up the route
     * @return a single string with instructions separated by underscores
     */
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

                if (curLength < 1) {

                    curLength = curLength * 1000;

                    if (curLength != 0) {
                        sb.append(String.format("Turn left after %.0f m._", curLength));
                    }
                } else {
                    sb.append(String.format("Turn left after %.1f km._", curLength));
                }

                curLength = 0.0;
            } else {
                if (curLength < 1) {

                    curLength = curLength * 1000;

                    if (curLength != 0) {
                        sb.append(String.format("Turn right after %.0f m._", curLength));
                    }
                } else {
                    sb.append(String.format("Turn right after %.1f km._", curLength));
                }
                curLength = 0.0;
            }

            if (first) first = false;

            dir = angleDegrees;
        }

        return sb.toString();
    }

    /**
     * Sends the generated directions into the UI’s list view.
     *
     * @param route the route to turn into step-by-step directions
     */
    public void setDirectionsPane(List<Road> route) {
        if (!view.getUIController().getDirectionsPane().visibleProperty().get()) {
            view.getUIController().getShowDirectionsPane().fire();
        }

        ListView<String> directions = view.getUIController().getStringListView();
        String[] cutDirections = stringCutter(routeInfo(route));
        for (String cut : cutDirections) {
            directions.getItems().add(cut);
        }
    }

    /**
     * Splits the instruction string on underscores into individual lines.
     */
    private String[] stringCutter(String input) {
        return input.split("_");
    }

    //FPS debugging
    private AnimationTimer fpsTimer;
    private long lastFpsTime = 0;
    private int renderedFrames = 0;
    private int realFps = 0;

    /**
     * Starts a simple timer that counts rendered frames per second.
     * The result will be shown in the corner if FPS display is enabled.
     */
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

    /**
     * Draws the current FPS count on the map, if the user has turned FPS display on.
     */
    private void drawFps() {
        if (fpsLabel == null) {
            fpsLabel = new Label();
            fpsLabel.setMouseTransparent(true);
            fpsLabel.setTextFill(Color.BLACK);
            fpsLabel.setStyle("-fx-font-size: 14px; -fx-background-color: rgba(255,255,255,0.7);");
            fpsLabel.translateXProperty().set((mapCanvas.getWidth())/2);
            fpsLabel.translateYProperty().set(0);
        }

        fpsLabel.setText("FPS: " + realFps);

        if (showFPS && !view.getUIController().getMapCanvasPane().getChildren().contains(fpsLabel)) {
            view.getUIController().getMapCanvasPane().getChildren().add(fpsLabel);
        } else if (!showFPS) {
            view.getUIController().getMapCanvasPane().getChildren().remove(fpsLabel);
        }
    }

    private double getElementLineWidth(ElementTypes elementType, Bound bound) {
        double scaleFactor = 1 / Math.sqrt(trans.determinant());
        double minPixelWidth = (MapUtil.getPixelsPerMeter(bound, mapCanvas) * scaleFactor) * elementType.WIDTH;

        return (Math.max(elementType.WIDTH * scaleFactor * 0.7, minPixelWidth));
    }

    public void createViaAddress(Pair<Integer, VBox> viaAddress) {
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

    public void setWaterColor(Color color) {
        waterColor = color;
    }


    /**
     * Updates hover label after a short delay when cursor rests over the map.
     */
    public void handleHover(double x, double y, Label lbl) {
        hoverTimer.stop();
        lbl.setVisible(false);
        hoverTimer.setOnFinished(ev -> {
            view.requestHoverRoadName(canvasToLatLon(x, y, mapBound, mapCanvas, trans), x, y, getCurrentBound());
            if (hoverElementName != null) {
                lbl.setText(hoverElementName);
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

    public void setHoverElementName(String elementName) {
        hoverElementName = elementName;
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

    public Address[] getSelectedAddresses() {
        return ui.getAddresses();
    }

    public void requestRedraw() {
        view.requestRedraw();
    }

    public void zoomToBound(Bound bound) {
        if (mapCanvas == null || trans == null) return;

        double screenWidth = mapCanvas.getWidth();
        double screenHeight = mapCanvas.getHeight();

        // Step 1: Compute geo center of the target bound
        float centerLon = (bound.getMaxLon() + bound.getMinLon()) / 2.0f;
        float centerLat = (bound.getMaxLat() + bound.getMinLat()) / 2.0f;

        // Step 2: Compare with current view center — EXIT EARLY if nearly equal
        Bound currentBound = getCurrentBound();
        float currentCenterLon = (currentBound.getMaxLon() + currentBound.getMinLon()) / 2.0f;
        float currentCenterLat = (currentBound.getMaxLat() + currentBound.getMinLat()) / 2.0f;

        float geoEpsilon = 0.0001f;
        if (Math.abs(centerLon - currentCenterLon) < geoEpsilon &&
                Math.abs(centerLat - currentCenterLat) < geoEpsilon) {
            return;
        }

        double boxWidth = Math.abs(bound.getMaxLon() - bound.getMinLon());
        double boxHeight = Math.abs(bound.getMaxLat() - bound.getMinLat());

        double currentGeoWidth = Math.abs(currentBound.getMaxLon() - currentBound.getMinLon());
        double currentGeoHeight = Math.abs(currentBound.getMaxLat() - currentBound.getMinLat());

        double pixelsPerGeoX = screenWidth / currentGeoWidth;
        double pixelsPerGeoY = screenHeight / currentGeoHeight;

        double zoomX = screenWidth / (boxWidth * pixelsPerGeoX);
        double zoomY = screenHeight / (boxHeight * pixelsPerGeoY);
        double zoomFactor = Math.min(zoomX, zoomY) * 0.85;

        centerOnGeo(centerLon, centerLat, screenWidth, screenHeight);

        zoom(zoomFactor, screenWidth / 2.0, screenHeight / 2.0);
    }


    public void centerOnGeo(float targetLon, float targetLat, double screenWidth, double screenHeight) {
        Bound currentBound = getCurrentBound();

        float currentLon = (currentBound.getMaxLon() + currentBound.getMinLon()) / 2.0f;
        float currentLat = (currentBound.getMaxLat() + currentBound.getMinLat()) / 2.0f;

        float dLon = targetLon - currentLon;
        float dLat = targetLat - currentLat;

        double pixelsPerGeoX = screenWidth / Math.abs(currentBound.getMaxLon() - currentBound.getMinLon());
        double pixelsPerGeoY = screenHeight / Math.abs(currentBound.getMaxLat() - currentBound.getMinLat());

        double dx = dLon * pixelsPerGeoX;
        double dy = -dLat * pixelsPerGeoY;

        double epsilon = 0.5;
        if (Math.abs(dx) > epsilon || Math.abs(dy) > epsilon) {
            pan(dx, dy);
        }
    }

    /**
     * Starts a smooth pan-and-zoom to make the given geographic area fit the view.
     *
     * @param bound    the target region to frame on screen
     * @param duration how long the animated transition should run
     */
    public void zoomToBoundAnimated(Bound bound, Duration duration) {
        zoomToBoundAnimated(bound, duration, null);
    }


    /**
     * Gradually moves and scales the map so that {@code bound} fills the viewport,
     * then snaps exactly into place. If provided, {@code onFinished} runs once the
     * motion completes.
     *
     * @param bound      the geographic box to zoom into
     * @param duration   length of the animation
     * @param onFinished optional callback after the animation ends
     */
    public void zoomToBoundAnimated(Bound bound, Duration duration, Runnable onFinished) {
        if (mapCanvas == null || trans == null) return;

        // 1) Capture the "start" state
        Affine startAffine = new Affine(trans);
        double startZoom = totalZoomFactor;

        // 2) Call your normal (instant) zoomToBound to compute the target transform
        zoomToBound(bound);
        double endZoom = totalZoomFactor;
        Affine endAffine = new Affine(trans);

        // 3) Revert back to start
        trans.setToTransform(startAffine);
        totalZoomFactor = startZoom;

        // 4) Pull out all six matrix entries from start/end
        double mxx0 = startAffine.getMxx(), mxy0 = startAffine.getMxy(),
                myx0 = startAffine.getMyx(), myy0 = startAffine.getMyy(),
                tx0 = startAffine.getTx(), ty0 = startAffine.getTy();

        double mxx1 = endAffine.getMxx(), mxy1 = endAffine.getMxy(),
                myx1 = endAffine.getMyx(), myy1 = endAffine.getMyy(),
                tx1 = endAffine.getTx(), ty1 = endAffine.getTy();

        // 5) Build the Timeline
        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(trans.mxxProperty(), mxx0),
                        new KeyValue(trans.mxyProperty(), mxy0),
                        new KeyValue(trans.myxProperty(), myx0),
                        new KeyValue(trans.myyProperty(), myy0),
                        new KeyValue(trans.txProperty(), tx0),
                        new KeyValue(trans.tyProperty(), ty0)
                ),
                new KeyFrame(duration,
                        new KeyValue(trans.mxxProperty(), mxx1),
                        new KeyValue(trans.mxyProperty(), mxy1),
                        new KeyValue(trans.myxProperty(), myx1),
                        new KeyValue(trans.myyProperty(), myy1),
                        new KeyValue(trans.txProperty(), tx1),
                        new KeyValue(trans.tyProperty(), ty1)
                )
        );

        // During the animation, repaint under the in-flight transform,
        // and also interpolate totalZoomFactor so getCurrentZoom stays in sync.
        tl.currentTimeProperty().addListener((obs, oldT, nowT) -> {
            double frac = nowT.toMillis() / duration.toMillis();
            totalZoomFactor = (startZoom + frac * (endZoom - startZoom));
            if(onFinished != null) {
                view.requestRedraw(true);
            } else {
                requestRedraw();
            }
        });

        // 6) When finished, snap exactly to the end state
        tl.setOnFinished(evt -> {
            trans.setToTransform(endAffine);
            totalZoomFactor = endZoom;
            if(onFinished != null) {
                view.requestRedraw(true);
            } else {
                requestRedraw();
            }
            if(onFinished != null) {
                onFinished.run();
            }
        });

        tl.play();
    }

    /**
     * Highlight a single road in red to show its exact path.
     *
     * @param road the road segment to draw over the map canvas
     */
    public void drawRoadDebug(Road road) {
        gc.setLineWidth(getElementLineWidth(ElementTypes.HIGHWAY_MOTORWAY, getCurrentBound()));
        gc.setFill(chooseColorEffect(Color.RED));
        gc.setStroke(chooseColorEffect(Color.RED));
        road.draw(gc, mapBound, ElementTypes.HIGHWAY_MOTORWAY);
    }

    /**
     * Step through a saved bidirectional search sequence, alternately
     * drawing forward and backward expansions in red. Runs until all
     * visited edges have been shown, then returns control to normal rendering.
     *
     * @param visited      list of forward-search edge lists, one per phase
     * @param visitedBack  list of backward-search edge lists, one per phase
     * @param bound        the region to frame during playback
     * @param routePinList    pins to overlay while animating
     */
    public void performDijkstraDebug(List<List<Road>> visited, List<List<Road>> visitedBack, Bound bound, List<Pin> routePinList) {
        zoomToBoundAnimated(bound, new Duration(500), () -> {

            djikstraDrawing = true;
            stage.setResizable(false);
            AtomicInteger frontIdx = new AtomicInteger(0);
        AtomicInteger backIdx = new AtomicInteger(0);

        AtomicInteger listIdx = new AtomicInteger(0);

            System.out.println("Size of first: " + visited.get(0).size());
            System.out.println("Size of back: " + visitedBack.get(0).size());



            gc.setLineWidth(getElementLineWidth(ElementTypes.HIGHWAY_MOTORWAY, getCurrentBound()));
        gc.setFill(Color.RED);
        gc.setStroke(Color.RED);
        final boolean[] drawVisit = {true};

        Timeline timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);

        KeyFrame frame = new KeyFrame(new Duration(1), (ActionEvent evt) -> {

            int backListSize = visitedBack.get(listIdx.get()).size() - 1;
            int frontListSize = visited.get(listIdx.get()).size() - 1;

            if (frontIdx.get() != frontListSize || backIdx.get() != backListSize) {

                if(frontIdx.get() != frontListSize && drawVisit[0]) {

                    visited.get(listIdx.get()).get(frontIdx.get()).draw(gc, mapBound, ElementTypes.ROUTE);
                    frontIdx.getAndIncrement();

                    if(backIdx.get() != backListSize) {
                        drawVisit[0] = false;
                    }

                } else if(backIdx.get() != backListSize && !drawVisit[0]) {


                    visitedBack.get(listIdx.get()).get(backIdx.get()).draw(gc, mapBound, ElementTypes.ROUTE);
                    backIdx.getAndIncrement();

                    if(frontIdx.get() != frontListSize) {
                        drawVisit[0] = true;
                    }

                }



            } else {

                if(listIdx.get() != visited.size() - 1) {
                    frontIdx.set(0);
                    backIdx.set(0);
                    listIdx.getAndIncrement();
                } else {
                    System.out.println("Stopped");
                    djikstraDrawing = false;
                    stage.setResizable(true);
                    requestRedraw();
                    timeline.stop();
                }

            }
        });

        timeline.getKeyFrames().add(frame);

        timeline.play();
        });
    }


    /**
     * Displays a warning when no route could be found.
     */
    public void noPathFound() {
        if (view.getUIController().getDirectionsPane().visibleProperty().get()) {
            view.getUIController().getShowDirectionsPane().fire();
        }
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("No Path Found");
        alert.setHeaderText(null);
        alert.setContentText("No path was found.");
        alert.showAndWait();
    }


}