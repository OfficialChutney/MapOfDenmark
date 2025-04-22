package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.View.Controllers.LoadingController;

public class numseView {

    private Controller controller;
    private Launcher launcher;
    private Loader loader;
    private View view;

    public numseView(Controller controller) {
        this.controller = controller;
        this.launcher = new Launcher(this);
        this.loader = new Loader();
        this.view = new View(controller.getModel());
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

    public View startMapApplication() {
        view.start();
        return view;
    }



}
