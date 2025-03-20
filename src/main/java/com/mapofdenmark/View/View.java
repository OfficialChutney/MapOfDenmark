package com.mapofdenmark.View;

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

public class View {

    Affine trans = new Affine();
    public Canvas canvas = new Canvas(800, 600);
    GraphicsContext gc = canvas.getGraphicsContext2D();

    public View(Stage stage){
        setupApplication(stage);

    }

    void setupApplication(Stage stage){
        //element prepare
        BorderPane UIRoot = new BorderPane();
        StackPane pane = new StackPane();

        // Create UI Elements
        UserInterface ui = new UserInterface(UIRoot);
        // debugging rectangles
        Rectangle redRectangle = new Rectangle(100, 100, Color.RED);
        Rectangle greenRectangle = new Rectangle(80, 80, Color.GREEN);
        Rectangle blueRectangle = new Rectangle(60, 60, Color.BLUE);
        Rectangle brownRectangle = new Rectangle(40, 40, Color.BROWN);
        Rectangle whiteRectangle = new Rectangle(20, 20, Color.WHITE);

        //layering
        redraw();
        canvas.setPickOnBounds(false);
        ui.getRoot().setPickOnBounds(false);
        pane.getChildren().addAll(canvas,redRectangle, greenRectangle, blueRectangle, brownRectangle, whiteRectangle, ui.getRoot());

        //stage setup
        Scene scene = new Scene(pane, 800, 600);
        stage.setTitle("Map of Denmark");
        stage.setScene(scene);
        stage.show();
    }

    public void redraw(){
        //debug gc
        gc.setTransform(new Affine());
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setTransform(trans);
        gc.setLineWidth(1/Math.sqrt(trans.determinant()));
        gc.setStroke(Color.CRIMSON);
        //debug line
        gc.beginPath();
        gc.moveTo(1, 100);
        gc.lineTo(200, 1);
        gc.stroke();
    }

    public void pan(double dx, double dy) {
        trans.prependTranslation(dx, dy);
        redraw();
    }

    void zoom(){

    }

    public Point2D mousetoModel(double lastX, double lastY) {
        try {
            return trans.inverseTransform(lastX, lastY);
        } catch (NonInvertibleTransformException e) {
            // TODO Auto-generated catch block
            throw new RuntimeException(e);
        }

    }

}
