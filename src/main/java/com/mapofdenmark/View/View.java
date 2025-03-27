package com.mapofdenmark.View;

import com.mapofdenmark.Model.ADT.DistanceUtils;
import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.ElementWrapper;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.OSMParser;
import javafx.geometry.Rectangle2D;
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
import javafx.scene.shape.*;
import org.w3c.dom.Text;

public class View {

    Affine trans = new Affine();
    public Canvas canvas = new Canvas(640, 480);
    GraphicsContext gc = canvas.getGraphicsContext2D();
    Model model;
    UserInterface ui;
    private double initialZoomLevel;
    private double totalZoomFactor = 1.0;

    public View(Stage stage, Model model){
        this.model = model;
        setupApplication(stage);
    }

    void setupApplication(Stage stage){
        //bound-based zoom level from left to right of map
        initialZoomLevel = DistanceUtils.distance(Bound.getMinLat(), Bound.getMinLon(), Bound.getMaxLat(), Bound.getMinLon());

        //make containers
        BorderPane UIRoot = new BorderPane();
        StackPane pane = new StackPane();

        //make UI Elements
        ui = new UserInterface(UIRoot);
        //ui.setZoomText(getZoomLevel(totalZoomFactor));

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
        gc.setFill(Color.WHITE);
        gc.setStroke(Color.CRIMSON);
        redraw();

        //stage setup
        Scene scene = new Scene(pane, 640, 480);
        stage.setTitle("Map of Denmark");
        stage.setScene(scene);
        stage.show();
    }

    public void redraw(){
        //setup graphic context
        gc.setTransform(new Affine());
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setTransform(trans);

        gc.setLineWidth(1/Math.sqrt(trans.determinant()));
        //draw graphic content AKA the map XD
        for (long id : model.getWays().getKeySet()) {
            model.getWays().getValue(id).draw(gc, model.getNodes());
        }

        ui.drawZoomText(getZoomLevel(totalZoomFactor));

    }

    public void pan(double dx, double dy) {
        trans.prependTranslation(dx, dy);
        redraw();
    }

    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        try {
            totalZoomFactor *= zoomFactor;
            Point2D pivotInWorld = canvas.getLocalToParentTransform().inverseTransform(mouseX, mouseY);

            trans.prependTranslation(-pivotInWorld.getX(), -pivotInWorld.getY());
            trans.prependScale(zoomFactor, zoomFactor);
            trans.prependTranslation(pivotInWorld.getX(), pivotInWorld.getY());
            redraw();

        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    public double getZoomLevel(double totalZoomFactor) {
        return initialZoomLevel / totalZoomFactor;
    }

}
