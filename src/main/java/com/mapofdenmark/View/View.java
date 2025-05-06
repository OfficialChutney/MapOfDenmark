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

    public void startLauncher() {
        launcher.start();
    }

    public void launcherFileChoosen(String file) {
        launcher.stop();
        controller.startParsing(file);
    }

    public LoadingController startLoader() {
        return loader.start();
    }

    public void parsingDone(String name) {
        this.fileName = name;
        loader.stop();
        controller.parsingDone(name);
    }

    public void startMapApplication(String name) {
        this.mapView = new MapView(mapBound, this);
        MapViewController mapViewController = mapView.initialize();
        controller.setUiController(mapViewController);
        mapView.setMapCanvas(mapViewController.getMapCanvas());
        mapView.setTrans(mapViewController.getTrans());
        mapView.start(name);
    }

    public void pan(double dx, double dy) {
        mapView.pan(dx, dy);
    }

    public Canvas getMapCanvas() {
        return getUIController().getMapCanvas();
    }

    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        mapView.zoom(zoomFactor, mouseX, mouseY);
    }

    public void setColorDarkMode(boolean darkMode) {
        mapView.setColor_darkmode(darkMode);
    }

    public void setColorGrayMode(boolean grayMode) {
        mapView.setColor_grayscale(grayMode);
    }

    public void setEpilepsyMode(boolean epilepsyMode) {
        mapView.setColor_epilepsy(epilepsyMode);
    }

    public void setDebugDecimation(boolean debugDecimation) {
        mapView.setDebugDecimation(debugDecimation);
    }

    public void setDebugPadding(boolean debugPadding) {
        mapView.setDebugPadding(debugPadding);
    }

    public void setShowFPS(boolean showFPS) {
        mapView.setShowFPS(showFPS);
    }

    public MapViewController getUiController() {
        return controller.getUiController();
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

    public void handleHover(double x, double y, Label lbl) {
        mapView.handleHover(x, y, lbl);
    }

    public void requestHoverRoadName(Point2D.Float queryPoint, double screenX, double screenY, Bound currentBound) {
        controller.requestHoverRoadName(queryPoint, screenX, screenY, currentBound);
    }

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

    public void redraw(EnumMap<ElementTypes, KDTree<Way>> wayMap, EnumMap<ElementTypes, KDTree<Place>> placeMap, List<Pin> pinList, List<Pin> routePinList, List<Road> route, Bound bound) {
        mapView.redraw(wayMap, placeMap, pinList, routePinList, route, bound);
    }

    public Address[] getSelectedAddresses() {
        return mapView.getSelectedAddresses();
    }

    public void setDirectionsPane(List<Road> route) {
        mapView.setDirectionsPane(route);
    }

    public void requestRedraw() {
        controller.requestRedraw();
    }

    public void requestRedraw(boolean djikstraRun) {
        controller.requestRedraw(null, djikstraRun);
    }

    public void performDijkstraDebug(List<List<Road>> visited, List<List<Road>> visitedBack, Bound bound, List<Pin> routePinList) {
        mapView.performDijkstraDebug(visited, visitedBack, bound, routePinList);
    }

    public void drawRoadDebug(Road road) {
        mapView.drawRoadDebug(road);
    }


}
