package com.mapofdenmark.View;

import com.mapofdenmark.Model.Model;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.geometry.Point2D;
import java.io.IOException;

public class View {
    private final Model model;
    private final Affine transform = new Affine();

    @FXML private BorderPane root;
    @FXML private Canvas mapCanvas;

    private GraphicsContext graphicsContext;

    public View(Model model) throws IOException {
        this.model = model;
        loadFXML();
        initialize();
    }

    private void loadFXML() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("../../../../resources/MapLayout.fxml"));
        loader.setController(this);
        loader.setRoot(this);
        loader.load();
    }

    private void initialize() {
        setupCanvas();
        setupEventHandlers();
        drawInitialMap();
    }

    private void setupCanvas() {
        graphicsContext = mapCanvas.getGraphicsContext2D();
        mapCanvas.widthProperty().bind(root.widthProperty().subtract(225)); // Account for sidebar
        mapCanvas.heightProperty().bind(root.heightProperty());
    }

    private void setupEventHandlers() {
        mapCanvas.widthProperty().addListener(e -> redrawMap());
        mapCanvas.heightProperty().addListener(e -> redrawMap());
    }

    private void drawInitialMap() {
        graphicsContext.setFill(Color.WHITE);
        graphicsContext.setStroke(Color.CRIMSON);
        redrawMap();
    }

    public void redrawMap() {
        if (graphicsContext == null || model == null) return;

        // Clear and prepare canvas
        graphicsContext.setTransform(new Affine());
        graphicsContext.fillRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());
        graphicsContext.setTransform(transform);

        // Set dynamic line width based on zoom level
        graphicsContext.setLineWidth(1 / Math.sqrt(transform.determinant()));

        // Draw all map features
        if (model.getWays() != null) {
            model.getWays().getKeySet().forEach(id ->
                    model.getWays().getValue(id).draw(graphicsContext, model.getNodes())
            );
        }
    }

    public void pan(double dx, double dy) {
        transform.prependTranslation(dx, dy);
        redrawMap();
    }

    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        try {
            Point2D pivotInWorld = mapCanvas.getLocalToParentTransform().inverseTransform(mouseX, mouseY);
            transform.prependTranslation(-pivotInWorld.getX(), -pivotInWorld.getY());
            transform.prependScale(zoomFactor, zoomFactor);
            transform.prependTranslation(pivotInWorld.getX(), pivotInWorld.getY());
            redrawMap();
        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    public double getZoomLevel() {
        return transform.getMxx();
    }

    public BorderPane getRoot() {
        return root;
    }

    public Canvas getCanvas() {
        return mapCanvas;
    }
}
    /*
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
*/


