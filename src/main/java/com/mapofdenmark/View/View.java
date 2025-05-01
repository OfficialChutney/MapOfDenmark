package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.View.Controllers.LoadingController;
import com.mapofdenmark.View.Controllers.UIController;
import javafx.scene.canvas.Canvas;

public class View {

    private Controller controller;
    private Launcher launcher;
    private Loader loader;
    private MapView mapView;
    private String fileName;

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

    public UIController startMapApplication(String name) {
        this.mapView = new MapView(controller.getModel());
        UIController uiController = mapView.initialize(name);
        mapView.start();
        return uiController;
    }

    public void pan(double dx, double dy) {
        mapView.pan(dx, dy);
    }

    public Canvas getMapCanvas() {
        return mapView.getMapCanvas();
    }

    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        mapView.zoom(zoomFactor, mouseX, mouseY);
    }

    public void setColorDarkMode(boolean darkMode) {
        mapView.setColor_darkmode(darkMode);
    }

    public void setColorGrayMode(boolean grayMode) {
        mapView.setColor_darkmode(grayMode);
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

}
