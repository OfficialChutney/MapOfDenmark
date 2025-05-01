package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Place;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.View.Controllers.LoadingController;
import com.mapofdenmark.View.Controllers.UIController;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Affine;

import java.awt.geom.Point2D;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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
        UIController uiController = mapView.initialize();
        controller.setUiController(uiController);
        mapView.setMapCanvas(uiController.getMapCanvas());
        mapView.setTrans(uiController.getTrans());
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

    public UIController getUiController(){
        return controller.getUiController();
    }

    public String getFileName(){
        return fileName;
    }

    public void setMapBound(Bound mapBound){
        this.mapBound = mapBound;
    }

    public Bound getMapBound(){
        return mapBound;
    }

    public void handleHover(double x, double y, Label lbl) {
        mapView.handleHover(x, y, lbl);
    }

    public void requestHoverRoadName(Point2D.Float queryPoint) {
        controller.requestHoverRoadName(queryPoint);
    }

    public void setHoverRoadName(String roadName) {
        mapView.setHoverRoadName(roadName);
    }

    public UIController getUIController(){
        return controller.getUiController();
    }

    public void setShowPins(boolean showPins) {
        mapView.setShowPins(showPins);
    }

    public void createViaAddress(Map.Entry<Integer, VBox> viaAddress) {
        mapView.createViaAddress(viaAddress);
    }

    public void removeViaAddress(int id) {
        mapView.removeViaAddress(id);
    }

    public void addEventToSearchBar(SearchBar searchBar) {
        controller.addEventToSearchBar(searchBar);
    }

    public void redraw(EnumMap<ElementTypes, KDTree<Way>> wayMap, EnumMap<ElementTypes, KDTree<Place>> placeMap, List<Pin> pinList, List<Pin> routePinList, List<Road> route) {
        mapView.redraw(wayMap, placeMap, pinList, routePinList, route);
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


    }
