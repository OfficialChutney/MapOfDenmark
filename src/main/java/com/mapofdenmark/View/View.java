package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Elements.Place;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Controller.UIControllers.LoadingController;
import com.mapofdenmark.Controller.UIControllers.MapViewController;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.awt.geom.Point2D;
import java.util.EnumMap;
import java.util.List;
import java.util.Queue;

/**
 * Oversees application-wide display logic: from launcher dialogs to live map rendering.
 * <p>
 * Delegates user actions (file selection, panning, zooming, mode toggles) to underlying
 * Controller and MapView, managing lifecycle of UI components like the launcher and loader.
 * </p>
 */
public class View {

    private Controller controller;
    private Launcher launcher;
    private Loader loader;
    private MapView mapView;
    private String fileName;
    private Bound mapBound;


    public View(Controller controller) {
        this.controller = controller;
        this.launcher = new Launcher(this);
        this.loader = new Loader();
    }

    /**
     * Shows the initial file-picker window.
     */
    public void startLauncher() {
        launcher.start();
    }

    /**
     * Called when user picks a file: closes launcher and starts parsing.
     *
     * @param file path to chosen OSM or archive
     */
    public void launcherFileChoosen(String file) {
        launcher.stop();
        controller.startParsing(file);
    }

    /**
     * Displays the loading dialog and returns its controller for progress updates.
     */
    public LoadingController startLoader() {
        return loader.start();
    }

    /**
     * Invoked when parsing completes: hides loader and notifies main controller.
     *
     * @param name base name for data file
     */
    public void parsingDone(String name) {
        this.fileName = name;
        loader.stop();
        controller.parsingDone(name);
    }

    /**
     * Sets up and shows the interactive map view.
     *
     * @param name map display title (usually derived from fileName)
     */
    public void startMapApplication(String name) {
        this.mapView = new MapView(mapBound, this);
        MapViewController mapViewController = mapView.initialize();
        controller.setUiController(mapViewController);
        mapView.setMapCanvas(mapViewController.getMapCanvas());
        mapView.setTrans(mapViewController.getTrans());
        mapView.start(name);
    }

    /**
     * Pans the map display by the given pixel offsets.
     */
    public void pan(double dx, double dy) {
        mapView.pan(dx, dy);
    }


    public Canvas getMapCanvas() {
        return getUIController().getMapCanvas();
    }

    /**
     * Zooms the map around the specified canvas coordinates.
     */
    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        mapView.zoom(zoomFactor, mouseX, mouseY);
    }

    /**
     * Toggles dark color scheme on the map.
     */
    public void setColorDarkMode(boolean darkMode) {
        mapView.setColor_darkmode(darkMode);
    }

    /**
     * Toggles grayscale color scheme on the map.
     */
    public void setColorGrayMode(boolean grayMode) {
        mapView.setColor_grayscale(grayMode);
    }

    /**
     * Toggles random colors scheme on the map.
     */
    public void setEpilepsyMode(boolean epilepsyMode) {
        mapView.setColor_epilepsy(epilepsyMode);
    }

    /**
     * Enables or disables node-decimation debugging overlay.
     */
    public void setDebugDecimation(boolean debugDecimation) {
        mapView.setDebugDecimation(debugDecimation);
    }

    /**
     * Enables or disables padding debug overlay.
     */
    public void setDebugPadding(boolean debugPadding) {
        mapView.setDebugPadding(debugPadding);
    }

    /**
     * Shows or hides the FPS counter on the map.
     */
    public void setShowFPS(boolean showFPS) {
        mapView.setShowFPS(showFPS);
    }

    public String getFileName() {
        return fileName;
    }

    public void setMapBound(Bound mapBound) {
        this.mapBound = mapBound;
    }

    public Bound getMapBound() {
        return mapBound;
    }

    /**
     * Delegates hover queries to the map view.
     */
    public void handleHover(double x, double y, Label lbl) {
        mapView.handleHover(x, y, lbl);
    }

    /**
     * Informs controller to look up a road name at the given map coordinates.
     */
    public void requestHoverRoadName(Point2D.Float queryPoint, double screenX, double screenY, Bound currentBound) {
        controller.requestHoverRoadName(queryPoint, screenX, screenY, currentBound);
    }

    /**
     * Sets the text shown on hover overlays.
     */
    public void setHoverElementName(String elementName) {
        mapView.setHoverElementName(elementName);
    }

    public MapViewController getUIController() {
        return controller.getUiController();
    }

    public void setShowPins(boolean showPins) {
        mapView.setShowPins(showPins);
    }

    public void createViaAddress(Pair<Integer, VBox> viaAddress) {
        mapView.createViaAddress(viaAddress);
    }

    public void removeViaAddress(int id) {
        mapView.removeViaAddress(id);
    }

    public void addEventToSearchBar(SearchBar searchBar) {
        controller.addEventToSearchBar(searchBar);
    }

    /**
     * Triggers a redraw of all map layers.
     */
    public void redraw(EnumMap<ElementTypes, KDTree<Way>> wayMap, EnumMap<ElementTypes, KDTree<Place>> placeMap, List<Pin> pinList, List<Pin> routePinList, List<Road> route, Bound bound) {
        mapView.redraw(wayMap, placeMap, pinList, routePinList, route, bound);
    }

    /**
     * Fetches the addresses currently selected in the UI.
     */
    public Address[] getSelectedAddresses() {
        return mapView.getSelectedAddresses();
    }

    /**
     * Updates the directions pane with the given route.
     */
    public void setDirectionsPane(List<Road> route) {
        mapView.setDirectionsPane(route);
    }

    /**
     * Tells the map view to re-render (for example after a style change).
     */
    public void requestRedraw() {
        controller.requestRedraw();
    }

    /**
     * Re-renders the map, optionally flashing Dijkstra debug layers.
     */
    public void requestRedraw(boolean djikstraRun) {
        controller.requestRedraw(null, djikstraRun);
    }

    /**
     * Plays Dijkstra search debug animation on the map.
     */
    public void performDijkstraDebug(List<List<Road>> visited, List<List<Road>> visitedBack, Bound bound, List<Pin> routePinList) {
        mapView.performDijkstraDebug(visited, visitedBack, bound, routePinList);
    }

    /**
     * Highlights a specific road segment in red for debugging.
     */
    public void drawRoadDebug(Road road) {
        mapView.drawRoadDebug(road);
    }

    /**
     * Notifies user that no valid path was found.
     */
    public void noPathFound() {
        mapView.noPathFound();
    }


}
