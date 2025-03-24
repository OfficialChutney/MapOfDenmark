package com.mapofdenmark.View;

import com.mapofdenmark.Model.ADT.IntHashMap;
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

    public View(Stage stage, Model model){
        this.model = model;
        setupApplication(stage);
    }

    void setupApplication(Stage stage){
        //make containers
        BorderPane UIRoot = new BorderPane();
        StackPane pane = new StackPane();

        //make UI Elements
        ui = new UserInterface(UIRoot);


        //allow resizing
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());

        //layering
        canvas.setPickOnBounds(false);
        ui.getRoot().setPickOnBounds(false);
        pane.getChildren().addAll(canvas, ui.getRoot());

        // Redraw on resize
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

    }

    public void pan(double dx, double dy) {
        trans.prependTranslation(dx, dy);
        redraw();
    }

    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        try {
            // Convert mouse position from screen space to world space
            Point2D pivotInWorld = canvas.getLocalToParentTransform().inverseTransform(mouseX, mouseY);

            // Move pivot to origin, apply scale, move it back
            trans.prependTranslation(-pivotInWorld.getX(), -pivotInWorld.getY());
            trans.prependScale(zoomFactor, zoomFactor);
            trans.prependTranslation(pivotInWorld.getX(), pivotInWorld.getY());

            //set zoom level
            ui.setZoomText(getZoomLevel());

            redraw();
        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    public double getZoomLevel() {
        return trans.getMxx();
    }

}
