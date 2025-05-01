package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.View.Controllers.LoadingController;

public class View {

    private Controller controller;
    private Launcher launcher;
    private Loader loader;
    private MapView mapView;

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

    public void stopLoader() {
        loader.stop();
    }

    public MapView startMapApplication(String name) {
        this.mapView = new MapView(controller.getModel(), name);
        mapView.start();
        return mapView;
    }



}
