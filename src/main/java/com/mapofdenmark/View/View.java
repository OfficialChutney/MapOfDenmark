package com.mapofdenmark.View;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Relation;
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

public class View {

    Affine trans = new Affine();
    public Canvas canvas = new Canvas(640, 480);
    GraphicsContext gc = canvas.getGraphicsContext2D();
    Model model;
    UserInterface ui;
    private double initialZoomLevel;
    private double totalZoomFactor = 1.0;
    Bound bound;

    public View(Stage stage, Model model) {
        this.model = model;
        setupApplication(stage);
    }

    void setupApplication(Stage stage) {
        //bound-based zoom level from left to right of map
        bound = ContentWrapper.getBound();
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

//        Point2D upperLeft = null;
//        Point2D bottomRight = null;
//        try {
//            upperLeft = trans.inverseTransform(new Point2D(0, 0));
//            bottomRight = trans.inverseTransform(new Point2D(canvas.getWidth(), canvas.getHeight()));
//        } catch (Exception e) {
//            System.out.printf(e.getLocalizedMessage());
//        }

//        for (ElementTypes elementType : ContentWrapper.getEnumMap().keySet()) {
//            KDTree<Way> kdTree = ContentWrapper.getEnumMap().get(elementType);
//
//            Color color = ElementTypeColorMap.getColorForElementType(elementType);
//
//            for (Way way : kdTree.getItems()) {
//                if (way instanceof Relation r) {
//                    r.draw(gc, bound, color, elementType);
//                } else {
//                    way.draw(gc, bound, color, elementType);
//                }
//
//            }
//
//        }


        for (ElementTypes type : ElementTypes.values()) {

            if (type.name().startsWith("BOUNDARY_")) {

                if (ContentWrapper.getBoundaryMap().get(type) != null) {

                    for (Way way : ContentWrapper.getBoundaryMap().get(type).getItems()) {

                        if (way instanceof Relation r) {
                            r.draw(gc, bound, type.color);
                        } else {
                            way.draw(gc, bound, type.color);
                        }
                    }
                }
            }
        }


        for (ElementTypes type : ElementTypes.values()) {

            if (!(type.name().startsWith("BOUNDARY_"))) {

                if (ContentWrapper.getBoundaryMap().get(type) != null) {

                    for (Way way : ContentWrapper.getEnumMap().get(type).getItems()) {

                        if (way instanceof Relation r) {
                            r.draw(gc, bound, type.color);
                        } else {
                            way.draw(gc, bound, type.color);
                        }
                    }
                }
            }
        }


        gc.setFill(Color.WHITE);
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

}
