package com.mapofdenmark.View;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.Pathfinder;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.View.Controllers.UIController;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.geom.Point2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Visningskomponent til at tegne og interagere med et Danmarkskort.
 * Håndterer panorering, zoomning, ruteberegning, pins, tilfældige farver og hover-info.
 */
public class MapView {

    // Transform og grafik-kontekst
    private final Affine trans = new Affine();
    private GraphicsContext gc;

    // UI-controller og scene
    private UIController controller;
    private Stage stage;
    private UI ui;

    // Underliggende data-model
    private final Model model;

    // Zoom-indstillinger
    private double initialZoomLevel;
    private double totalZoomFactor = 1.0;
    private int nodeDecimationInterval = 20;

    // Ruteplanlægning
    private TransportOption transportOption;
    private Iterable<Road> route;
    private boolean suppressTransportChange = false;

    // Farvehåndtering
    private final BooleanProperty randomColorBoolean = new SimpleBooleanProperty(false);
    private final Random rand = new Random();
    private Color waterColor = Color.web("#aad3df");

    // Pins
    private final List<Pin> pinList = new ArrayList<>();
    private boolean showPins = true;
    private boolean placePins = false;

    // Hover-info
    private PauseTransition hoverTimer;
    private FadeTransition fadeIn;

    /**
     * Opretter visningen med tilknyttet data-model.
     * @param model data-modellen med kort- og ruteoplysninger
     */
    public MapView(Model model) {
        this.model = model;
        this.stage = new Stage();
        this.transportOption = null;
        initialize();
        screenShot();
    }

    /**
     * Initialiserer FXML-layout, controller og UI-lyttere.
     */
    public void initialize() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/UIv2.fxml"));
            Parent root = fxmlLoader.load();
            controller = fxmlLoader.getController();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Map of Denmark");

            // Random farve toggle
            randomColorBoolean.bind(controller.getRandomColor().selectedProperty());
            randomColorBoolean.addListener((obs, oldV, newV) -> redraw());

            // Venstre panel visning
            controller.getLeftPane().setOnMouseEntered(e -> controller.getLeftPane().setOpacity(1));
            controller.getLeftPane().setOnMouseExited(e -> controller.getLeftPane().setOpacity(0.2));
            controller.getHideLeftPane().selectedProperty().addListener((obs, was, isSel) -> {
                controller.getLeftPane().setVisible(!isSel);
                controller.getLeftPane().setManaged(!isSel);
            });

            // Pins events
            controller.getMapCanvas().setOnMouseClicked(e -> {
                if (placePins) {
                    Point2D.Float geo = canvasToLatLon(e.getX(), e.getY());
                    pinList.add(new Pin(randomColor(), geo, gc, this));
                    redraw();
                }
            });
            controller.getHidePins().selectedProperty().addListener((obs, was, hide) -> { showPins = !hide; redraw(); });
            controller.getDeletePins().setOnAction(e -> { pinList.clear(); redraw(); });
            controller.getDeleteLastPin().setOnAction(e -> {
                if (!pinList.isEmpty()) { pinList.remove(pinList.size() - 1); redraw(); }
            });
            controller.getPlacePins().selectedProperty().addListener((obs, was, place) -> {
                placePins = place;
                controller.getMapCanvas().setCursor(place ? Cursor.CROSSHAIR : Cursor.DEFAULT);
            });

            // Ruteknap
            controller.getRouteMenu().setOnMouseClicked(e -> findRoute());

            // Transportmode gensidig eksklusivitet
            CheckMenuItem bike = controller.getTransportModeBicycle();
            CheckMenuItem walk = controller.getTransportModeWalking();
            CheckMenuItem car = controller.getTransportModeCar();
            bike.selectedProperty().addListener((obs, was, isSel) -> {
                if (isSel) { walk.setSelected(false); car.setSelected(false); transportOption = TransportOption.BIKE; }
                else if (transportOption == TransportOption.BIKE) transportOption = null;
            });
            walk.selectedProperty().addListener((obs, was, isSel) -> {
                if (isSel) { bike.setSelected(false); car.setSelected(false); transportOption = TransportOption.WALK; }
                else if (transportOption == TransportOption.WALK) transportOption = null;
            });
            car.selectedProperty().addListener((obs, was, isSel) -> {
                if (isSel) { bike.setSelected(false); walk.setSelected(false); transportOption = TransportOption.CAR; }
                else if (transportOption == TransportOption.CAR) transportOption = null;
            });

            // Hover-info
            hoverTimer = new PauseTransition(Duration.seconds(2));
            fadeIn = new FadeTransition(Duration.millis(300), controller.getHoverInfoLabel());
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            controller.getMapCanvas().setOnMouseMoved(e -> handleHover(e.getX(), e.getY()));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Konfigurerer grafik, binding af størrelser og tegner første gang.
     */
    public void setUpApplication() {
        gc = controller.getMapCanvas().getGraphicsContext2D();
        ui = new UI(controller, model);
        controller.getMapCanvas().widthProperty().bind(controller.getMapCanvasPane().widthProperty());
        controller.getMapCanvas().heightProperty().bind(controller.getMapCanvasPane().heightProperty());
        controller.getMapCanvas().widthProperty().addListener(e -> redraw());
        controller.getMapCanvas().heightProperty().addListener(e -> redraw());
        gc.setFill(waterColor);
        redraw();
    }

    /**
     * Starter visningen ved at sætte zoomniveau og åbne vinduet.
     */
    public void start() {
        initializeZoomLevel(model.getMapBound());
        setUpApplication();
        stage.show();
    }

    /**
     * Beregner initialt zoomniveau ud fra kortets Bound.
     * @param bound kortets geografiske ramme
     */
    public void initializeZoomLevel(Bound bound) {
        initialZoomLevel = DistanceUtil.distance(
                -bound.getMinLat(), bound.getMinLon() / 0.56,
                -bound.getMinLat(), bound.getMaxLon() / 0.56
        );
    }

    /**
     * Tager screenshot ved første visning og gemmer det som et center-croppet ikon.
     */
    public void screenShot() {
        stage.setOnShown(evt -> {
            waterColor = Color.web("#444B4D");
            redraw();
            Canvas c = controller.getMapCanvas();
            double size = Math.min(c.getWidth(), c.getHeight());
            double x = (c.getWidth() - size) / 2;
            double y = (c.getHeight() - size) / 2;
            SnapshotParameters params = new SnapshotParameters();
            params.setViewport(new Rectangle2D(x, y, size, size));
            WritableImage img = new WritableImage((int) size, (int) size);
            c.snapshot(params, img);
            File dir = new File("./mapIcons"); dir.mkdirs();
            try {
                ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png",
                        new File(dir, model.getFilename() + ".png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
            waterColor = Color.web("#aad3df");
            redraw();
        });
    }

    /**
     * Tegner kort, rute og pins baseret på nuværende transform og zoom.
     */
    public void redraw() {
        Canvas c = controller.getMapCanvas();
        if (c.getWidth() <= 0 || c.getHeight() <= 0) return;
        gc.setTransform(new Affine());
        gc.setFill(waterColor);
        gc.fillRect(0, 0, c.getWidth(), c.getHeight());
        gc.setTransform(trans);
        gc.setLineWidth(1 / Math.sqrt(trans.determinant()));
        int zl = getZoomLevel(getCurrentZoom(totalZoomFactor));
        for (ElementTypes type : ElementTypes.values()) {
            if (type.layer > zl) continue;
            KDTree<Way> tree = model.getWayMap().get(type);
            if (tree == null) continue;
            double bw = 1 / Math.sqrt(trans.determinant()) * type.width;
            gc.setLineWidth(type.width >= 2 ? Math.max(bw, 0.08) : bw);
            List<Way> ways = tree.rangeSearch(getCurrentBound());
            for (Way w : ways) w.draw(gc, model.getMapBound(), type, nodeDecimationInterval);
        }
        if (route != null) for (Road r : route) r.draw(gc, model.getMapBound(), ElementTypes.ROUTE);
        if (showPins) for (Pin p : pinList) p.drawPin();
        ui.drawZoomIndicator(getCurrentZoom(totalZoomFactor), c.getWidth());
    }

    /**
     * Panorerer kortet med de angivne offsets.
     * @param dx vandret translation i pixels
     * @param dy lodret translation i pixels
     */
    public void pan(double dx, double dy) {
        trans.prependTranslation(dx, dy);
        redraw();
    }

    /**
     * Zoomer kortet omkring et givent punkt.
     * @param zoomFactor zoomfaktor
     * @param mouseX pivotets x-koordinat på canvas
     * @param mouseY pivotets y-koordinat på canvas
     */
    public void zoom(double zoomFactor, double mouseX, double mouseY) {
        try {
            double tmp = totalZoomFactor * zoomFactor;
            int zl = getZoomLevel(getCurrentZoom(tmp));
            if (zl >= 20 || zl <= 8) return;
            totalZoomFactor = tmp;
            javafx.geometry.Point2D pivot = controller.getMapCanvas()
                    .getLocalToParentTransform()
                    .inverseTransform(mouseX, mouseY);
            trans.prependTranslation(-pivot.getX(), -pivot.getY());
            trans.prependScale(zoomFactor, zoomFactor);
            trans.prependTranslation(pivot.getX(), pivot.getY());
            redraw();
        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    /**
     * Beregner og returnerer det synlige geografiske Bound for skærmen.
     * @return det geografiske bound for synligt område
     */
    public Bound getCurrentBound() {
        double pad = 0;
        double px = Math.min(pad, controller.getMapCanvas().getWidth() / 2);
        double py = Math.min(pad, controller.getMapCanvas().getHeight() / 2);
        Point2D.Float tl = canvasToLatLon(px, py);
        Point2D.Float br = canvasToLatLon(
                controller.getMapCanvas().getWidth() - px,
                controller.getMapCanvas().getHeight() - py);
        Bound b = new Bound();
        b.setLat(tl.y);
        b.setLat(br.y);
        b.setLon(tl.x);
        b.setLon(br.x);
        return b;
    }

    /**
     * Konverterer canvas-koordinater til geografiske koordinater (longitude, latitude).
     * @param canvasX x-koordinat på canvas
     * @param canvasY y-koordinat på canvas
     * @return et Point2D.Float med (longitude, latitude)
     */
    public Point2D.Float canvasToLatLon(double canvasX, double canvasY) {
        try {
            javafx.geometry.Point2D base = trans.inverseTransform(canvasX, canvasY);
            double w = controller.getMapCanvas().getWidth();
            double h = controller.getMapCanvas().getHeight();
            Bound mb = model.getMapBound();
            double sx = w / (mb.getMaxLon() - mb.getMinLon());
            double sy = h / (mb.getMaxLat() - mb.getMinLat());
            double s = Math.min(sx, sy);
            double ox = (w - (mb.getMaxLon() - mb.getMinLon()) * s) / 2;
            double oy = (h - (mb.getMaxLat() - mb.getMinLat()) * s) / 2;
            float lon = (float) (mb.getMaxLon() - (base.getX() - ox) / s);
            float lat = (float) (mb.getMinLat() + (base.getY() - oy) / s);
            return new Point2D.Float(lon, lat);
        } catch (NonInvertibleTransformException e) {
            System.err.println("Transform failed: " + e.getMessage());
            return new Point2D.Float();
        }
    }

    /**
     * Beregner den aktuelle zoomskala i kortkoordinater.
     * @param totalZoomFactor samlet zoomfaktor
     * @return zoomskala i kortkoordinater
     */
    public double getCurrentZoom(double totalZoomFactor) {
        return initialZoomLevel / totalZoomFactor;
    }

    /**
     * Konverterer geografiske koordinater til canvas-position.
     * @param geoPoint geografisk punkt (longitude, latitude)
     * @return canvas-koordinater
     */
    public Point2D.Float geoLocationToCanvas(Point2D.Float geoPoint) {
        double w = controller.getMapCanvas().getWidth();
        double h = controller.getMapCanvas().getHeight();
        Bound mb = model.getMapBound();
        double sx = w / (mb.getMaxLon() - mb.getMinLon());
        double sy = h / (mb.getMaxLat() - mb.getMinLat());
        double s = Math.min(sx, sy);
        double ox = (w - (mb.getMaxLon() - mb.getMinLon()) * s) / 2;
        double oy = (h - (mb.getMaxLat() - mb.getMinLat()) * s) / 2;
        float x = (float) (ox + (mb.getMaxLon() - geoPoint.x) * s);
        float y = (float) (oy + (geoPoint.y - mb.getMinLat()) * s);
        return new Point2D.Float(x, y);
    }

    /**
     * Oversætter den aktuelle zoomskala til et OSM-zoomniveau og justerer node-dekimation.
     * @param currentZoomLevel aktuel zoomskala i kortkoordinater
     * @return OSM-zoomniveau (8-20)
     */
    public int getZoomLevel(double currentZoomLevel) {
        if (currentZoomLevel <= 0.01) return 20;
        if (currentZoomLevel <= 0.5) return 19;
        if (currentZoomLevel <= 1) return 18;
        if (currentZoomLevel <= 2) return 17;
        if (currentZoomLevel <= 5) { nodeDecimationInterval = 1; return 16; }
        if (currentZoomLevel <= 10) { nodeDecimationInterval = 1; return 15; }
        if (currentZoomLevel <= 25) { nodeDecimationInterval = 5; return 14; }
        if (currentZoomLevel <= 50) { nodeDecimationInterval = 10; return 13; }
        if (currentZoomLevel <= 100) { nodeDecimationInterval = 50; return 12; }
        if (currentZoomLevel <= 200) { nodeDecimationInterval = 75; return 11; }
        if (currentZoomLevel <= 400) return 10;
        if (currentZoomLevel <= 800) return 9;
        return 8;
    }

    /**
     * Genererer en tilfældig JavaFX-farve til pins.
     * @return JavaFX Color-instans
     */
    public Color randomColor() {
        return Color.rgb(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
    }

    /**
     * Returnerer det underliggende canvas til kortet.
     * @return kortets Canvas-komponent
     */
    public Canvas getMapCanvas() {
        return controller.getMapCanvas();
    }

    /**
     * Returnerer den samlede zoomfaktor.
     * @return zoomfaktor
     */
    public double getTotalZoomFactor() {
        return totalZoomFactor;
    }

    /**
     * Finder og tegner rute mellem to adresser.
     * Hvis transportOption ikke er sat, vælges CAR som standard.
     */
    public void findRoute() {
        Address[] addressFromTo = ui.getAddresses();
        if (addressFromTo[0] == null || addressFromTo[1] == null) return;
        if (transportOption == null) transportOption = TransportOption.CAR;
        if (addressFromTo[0] == null || addressFromTo[1] == null) {
            return;
        }

        if(transportOption == null) {
            transportOption = TransportOption.CAR;
        }
        System.out.println(transportOption.name());
        Pathfinder pathfinder = model.pathfind(addressFromTo, transportOption);
        System.out.println("Calling drawRoute");
        drawRoute(pathfinder.pathTo());
    }

    /**
     * Sætter den fundne rute til visning og genoptegner kortet.
     * @param iterator iterable af Road-objekter, der udgør ruten
     */
    public void drawRoute(Iterable<Road> iterator) {
        route = iterator;
        if (route == null) System.out.println("No route found");
        if (route == null) {
            System.out.println("No route found");
        } else System.out.println("Route found");
        redraw();
    }

    /**
     * Håndterer visning af hover-info for nærmeste vej på kortet.
     * @param x musekoordinat x på canvas
     * @param y musekoordinat y på canvas
     */
    private void handleHover(double x, double y) {
        hoverTimer.stop();
        Label lbl = controller.getHoverInfoLabel();
        lbl.setVisible(false);
        hoverTimer.setOnFinished(ev -> {
            Point2D.Float geo = canvasToLatLon(x, y);
            String name = model.getNearestRoad(geo).getName();
            if (name != null) {
                lbl.setText("Vej: " + name);
                double lx = x + 15;
                double ly = y - 25;
                if (lx + lbl.getWidth() > controller.getMapCanvas().getWidth())
                    lx = x - lbl.getWidth() - 15;
                if (ly < 0) ly = 5;
                lbl.setLayoutX(lx);
                lbl.setLayoutY(ly);
                lbl.setOpacity(0);
                lbl.setVisible(true);
                fadeIn.playFromStart();
            }
        });
        hoverTimer.playFromStart();
    }
}
