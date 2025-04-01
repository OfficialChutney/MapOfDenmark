package com.mapofdenmark.View;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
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
        Bound bound = ContentWrapper.getBound();
        initialZoomLevel = DistanceUtil.distance(bound.getMinLat(), bound.getMinLon(), bound.getMaxLat(), bound.getMinLon());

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

        //redraw on resize
        canvas.widthProperty().addListener(e -> redraw());
        canvas.heightProperty().addListener(e -> redraw());

        //draw once
        gc.setFill(Color.WHITE);
        gc.setStroke(Color.BLACK);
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

        Point2D upperLeft = null;
        Point2D bottomRight = null;
        try {
            upperLeft = trans.inverseTransform(new Point2D(0, 0));
            bottomRight = trans.inverseTransform(new Point2D(canvas.getWidth(), canvas.getHeight()));
        } catch (Exception e) {
            System.out.printf(e.getLocalizedMessage());
        }

        List<KDNode> drawList;

        //draw graphic content AKA the map XD
        /*for (long id : model.getWays().getKeySet()) {
            model.getWays().getValue(id).draw(gc, model.getNodes());
        }*/


        ui.drawZoomIndicator(getZoomLevel(totalZoomFactor), canvas.getWidth());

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

    public void drawMeasurement(Point2D p1, Point2D p2) {
        GraphicsContext gc = canvas.getGraphicsContext2D(); // Or however you organize it
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight()); // optional if you want to clear previous measurement

        // Draw line
        gc.setStroke(Color.RED);
        gc.setLineWidth(2);
        gc.strokeLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());

        // Calculate distance (assuming you know how to convert pixels to km/m)
        double pixelDistance = p1.distance(p2);
        double kmDistance = pixelDistance / (canvas.getWidth() / initialZoomLevel); // You'll need to pass or store pixelsPerKm somewhere

        // Draw label at midpoint
        double midX = (p1.getX() + p2.getX()) / 2;
        double midY = (p1.getY() + p2.getY()) / 2;

        gc.setFill(Color.BLACK);
        gc.fillText(String.format("%.2f km", kmDistance), midX + 5, midY - 5);
    }


}
