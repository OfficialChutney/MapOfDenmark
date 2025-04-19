package com.mapofdenmark.View;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Way;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;

import java.util.List;

public class MapView {

    private Affine trans = new Affine();
    private Canvas canvas = new Canvas(640, 480);
    private GraphicsContext gc = canvas.getGraphicsContext2D();
    private UserInterface ui;
    private final Model model;

    private double initialZoomLevel;
    private double totalZoomFactor = 1.0;


    public MapView(Model model) {
        this.model = model;
    }

    public void initializeZoomLevel(Bound bound) {
        initialZoomLevel = DistanceUtil.distance
                (-bound.getMinLat(), bound.getMinLon() / 0.56, -bound.getMinLat(), bound.getMaxLon() / 0.56);
    }

    public void start() {
        initializeZoomLevel(model.getMapBound());
        setupApplication(new Stage(), model.getMapBound());
    }


    public void setupApplication(Stage stage, Bound bound) {
        //make containers
        BorderPane UIRoot = new BorderPane();
        StackPane pane = new StackPane();
        System.out.println(initialZoomLevel);
        System.out.println((bound.getMinLat() + " " + bound.getMinLon() + " " + bound.getMaxLat() + " " + bound.getMinLon()));

        //make UI Elements
        ui = new UserInterface(UIRoot, model);

        //allow resizing
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());

        //layering
        canvas.setPickOnBounds(false);
        ui.getRoot().setPickOnBounds(false);
        pane.getChildren().addAll(canvas, ui.getRoot());

        //redraw on resize
        canvas.widthProperty().addListener(e -> redraw());
        canvas.heightProperty().addListener(e -> redraw());

        //draw once
        gc.setFill(Color.web("#aad3df"));
        redraw();

        //stage setup
        Scene scene = new Scene(pane, 640, 480);
        stage.setTitle("Map of Denmark");
        stage.setScene(scene);
        stage.show();
    }

    public void redraw() {
        //setup graphic context
        gc.setTransform(new Affine());
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setTransform(trans);
        gc.setLineWidth(1 / Math.sqrt(trans.determinant()));
        System.out.println(getZoomLevel(getCurrentZoom(totalZoomFactor)));

        for (ElementTypes elementType : ElementTypes.values()) {

            if (elementType.layer > getZoomLevel(getCurrentZoom(totalZoomFactor)) || model.getWayMap().get(elementType) == null) continue;

            KDTree<Way> kdTree = model.getWayMap().get(elementType);
            Color color = elementType.color;

            List<Way> visibleWays = kdTree.rangeSearch(getCurrentBound());

            for (Way way : visibleWays) {
                way.draw(gc, model.getMapBound(), color);
            }

        }

        gc.setFill(Color.web("#aad3df"));
        ui.drawZoomIndicator(getCurrentZoom(totalZoomFactor), canvas.getWidth());

    }


    public void pan(double dx, double dy) {
        trans.prependTranslation(dx, dy);
        redraw();
    }

    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        try {
            double tempTotalZoom = totalZoomFactor * zoomFactor;
            if (getZoomLevel(getCurrentZoom(tempTotalZoom)) >= 20 || getZoomLevel(getCurrentZoom(tempTotalZoom)) <= 8) {
                return;
            }
            totalZoomFactor = tempTotalZoom;

            Point2D pivotInWorld = canvas.getLocalToParentTransform().inverseTransform(mouseX, mouseY);

            trans.prependTranslation(-pivotInWorld.getX(), -pivotInWorld.getY());
            trans.prependScale(zoomFactor, zoomFactor);
            trans.prependTranslation(pivotInWorld.getX(), pivotInWorld.getY());
            redraw();

        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    public double getCurrentZoom(double totalZoomFactor) {
        return initialZoomLevel / totalZoomFactor;
    }

    // OSM zoom levels: https://wiki.openstreetmap.org/wiki/Zoom_levels
    public int getZoomLevel(double currentZoomLevel) {
        if(currentZoomLevel <= 0.01){
            return 20;
        } else if(currentZoomLevel <= 0.5){
            return 19;
        } else if (currentZoomLevel <= 1) {
            return 18;
        } else if (currentZoomLevel <= 2) {
            return 17;
        } else if (currentZoomLevel <= 5) {
            return 16;
        } else if (currentZoomLevel <= 10) {
            return 15;
        } else if (currentZoomLevel <= 25) {
            return 14;
        } else if (currentZoomLevel <= 50) {
            return 13;
        } else if (currentZoomLevel <= 100) {
            return 12;
        } else if (currentZoomLevel <= 200) {
            return 11;
        } else if (currentZoomLevel <= 400) {
            return 10;
        } else if (currentZoomLevel <= 800){
            return 9;
        } else{
            return 8;
        }

    }

    public Bound getCurrentBound() {
        Bound screenBound = new Bound();

        float padding = 0;

        screenBound.setLon((float)canvasToLatLon(0 + (padding * 1.5),0).getX());
        screenBound.setLon((float)canvasToLatLon(canvas.getWidth() - (padding * 1.5),0).getX());

        screenBound.setLat((float)canvasToLatLon(0,0 + padding).getY());
        screenBound.setLat((float)canvasToLatLon(0,canvas.getHeight() - padding).getY());

        return screenBound;
    }

    public Point2D canvasToLatLon(double canvasX, double canvasY) {
        try {

            Bound bound = model.getMapBound();

            // Create inverse of view transform bcs of latitude and longitude are inverted of x y
            Affine inverseView = new Affine(trans);
            inverseView.invert();

            // Convert from view coordinates to base canvas coordinates
            Point2D baseCoords = inverseView.transform(canvasX, canvasY);

            // Now convert to geographic coordinates
            double scale = 640;
            double offsetX = ((canvas.getWidth() - (bound.getMaxLon() - bound.getMinLon()) * scale) / 2);
            double offsetY = ((canvas.getHeight() - (bound.getMaxLat() - bound.getMinLat()) * scale) / 2);

            // Reverse the X conversion
            double normalizedX = (baseCoords.getX() - offsetX) / scale;
            double longitude = bound.getMaxLon() - normalizedX * (bound.getMaxLon() - bound.getMinLon());

            // Reverse the Y conversion
            double normalizedY = (baseCoords.getY() - offsetY) / scale;
            double latitude = bound.getMinLat() + normalizedY * (bound.getMaxLat() - bound.getMinLat());

            //(-bound.getMinLat(), bound.getMinLon() / 0.56, -bound.getMinLat(), bound.getMaxLon() / 0.56);

            return new Point2D(longitude, latitude);
        } catch (NonInvertibleTransformException e) {
            System.err.println("Transform is not invertible");
            return new Point2D(0, 0);
        }
    }

    public Canvas getCanvas() {
        return canvas;
    }


}
