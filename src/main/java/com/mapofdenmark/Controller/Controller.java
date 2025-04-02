package com.mapofdenmark.Controller;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public class Controller {

    @FXML
    private Canvas canvas;

    private double lastX;
    private double lastY;

    @FXML
    public void initialize() {
        System.out.println("FXML er blevet initialiseret!");

        // Simple tegning for at teste canvas
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        addEventHandlers();
    }

    private void addEventHandlers() {
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
            Point2D sceneCoords = canvas.localToScene(e.getX(), e.getY());
            System.out.println("Zooming at: " + sceneCoords);
        });
    }

    private void handleMousePressed(MouseEvent e) {
        lastX = e.getX();
        lastY = e.getY();
        System.out.println("Mouse pressed at: " + lastX + ", " + lastY);
    }

    private void handleMouseDragged(MouseEvent e) {
        double dx = e.getX() - lastX;
        double dy = e.getY() - lastY;
        System.out.println("Dragging by: " + dx + ", " + dy);
        lastX = e.getX();
        lastY = e.getY();
    }
}
