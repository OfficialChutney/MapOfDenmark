package com.mapofdenmark.Controller;

import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.View.Controllers.UIController;
import com.mapofdenmark.View.MapView;
import com.mapofdenmark.View.View;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Point2D;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.util.Duration;


public class Controller {
    private double lastX;
    private double lastY;
    private View view;
    private Model model;
    // Hover information transitions
    private PauseTransition hoverTimer;
    private FadeTransition fadeIn;
    private UIController uiController;
    private TransportOption transportOption;
    private static boolean objectFileDone = false;

    public Controller() {
        view = new View(this);
        model = new Model(view);

    }


    private void initializeProgram(String name) {
        uiController = view.startMapApplication(name);
        initializePan();
        initializeZoom();
    }

    private void initializePan() {
        view.getMapCanvas().setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
        });

        view.getMapCanvas().setOnMouseDragged(e -> {
            double dx = e.getX() - lastX;
            double dy = e.getY() - lastY;

            if (e.isPrimaryButtonDown()) {
                view.pan(dx, dy);
            }
            lastX = e.getX();
            lastY = e.getY();
        });
    }

    private void initializeZoom() {
        view.getMapCanvas().setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.05 : 0.95;
            Point2D sceneCoords = view.getMapCanvas().localToScene(e.getX(), e.getY());
            view.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
        });
    }

    private void initializeDebugMode() {
        uiController.getDebugViewMargin().selectedProperty().addListener((obs, was, isNow) -> {
            view.setDebugPadding(isNow);
            redraw();
        });
        uiController.getDebugFullGeometry().selectedProperty().addListener((obs, was, isNow) -> {
            view.setDebugDecimation(isNow);
            redraw();
        });
        uiController.getShowFPS().selectedProperty().addListener((obs, was, isNow) -> {
            view.setShowFPS(isNow);
            redraw();
        });
    }

    public void initializePathChoiceButtons() {
        CheckMenuItem bike = uiController.getTransportModeBicycle();
        CheckMenuItem walk = uiController.getTransportModeWalking();
        CheckMenuItem car = uiController.getTransportModeCar();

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
        uiController.getRandomColor().selectedProperty().addListener((obs, was, place) -> {
            view.setEpilepsyMode(place);
            redraw();
        });

        uiController.getGrayScale().selectedProperty().addListener((obs, was, place) -> {
            view.setColorGrayMode(place);
            redraw();
        });

        uiController.getDarkMode().selectedProperty().addListener((obs, was, place) -> {
            view.setColorDarkMode(place);
            redraw();
        });
    }

    private void initializeHover() {

        uiController.getMapCanvas().setOnMouseMoved(e -> handleHover(e.getX(), e.getY()));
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

    public UIController getUiController(){
        return uiController;
    }
}
