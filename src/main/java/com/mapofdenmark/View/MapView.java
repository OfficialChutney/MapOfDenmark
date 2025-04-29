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
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;


import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.util.Duration;

import java.nio.file.Path;
import java.util.*;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.awt.geom.Point2D;

public class MapView {

    private Affine trans = new Affine();
    UIController controller;
    Stage stage;
    private GraphicsContext gc;

    private UI ui;
    private final Model model;

    private double initialZoomLevel;
    private double totalZoomFactor = 1.0;
    private int nodeDecimationInterval = 20; // higher = more decimation // initial is 20
    private TransportOption transportOption;

    //Random-Colors & Colors:
    private final BooleanProperty randomColorBoolean = new SimpleBooleanProperty(false);
    private Random rand = new Random();
    private Color waterColor = Color.web("#aad3df");

    //Transportation Mode
    private boolean suppressTransportChange = false;

    //Pins:
    private ArrayList<Pin> pinList = new ArrayList<>();
    private boolean showPins = true;
    private Iterable<Road> route;
    private boolean placePins = false;

    //HoverLabel:
    private FadeTransition fadeIn;
    private PauseTransition hoverTimer;


    public MapView(Model model) {
        this.model = model;
        stage = new Stage();
        transportOption = null;
        initialize();
        screenShot();
    }

    public void screenShot() {
        stage.setOnShown(event -> {
            waterColor = Color.web("#444B4D");
            redraw();

            Canvas canvas = controller.getMapCanvas();

            double width = canvas.getWidth();
            double height = canvas.getHeight();
            double size = Math.min(width, height); // make it square

            // Calculate top-left point for center crop
            double x = (width - size) / 2;
            double y = (height - size) / 2;

            // Set viewport to center-cropped square area
            SnapshotParameters params = new SnapshotParameters();
            params.setViewport(new Rectangle2D(x, y, size, size));

            WritableImage image = new WritableImage((int) size, (int) size);
            canvas.snapshot(params, image);

            String mapName = model.getFilename();
            File outputFile = new File("./mapIcons/" + mapName + ".png");
            outputFile.getParentFile().mkdirs();

            try {
                ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", outputFile);
                System.out.println("Screenshot saved to: " + outputFile.getAbsolutePath());
            } catch (IOException e) {
                e.printStackTrace();
            }
            waterColor = Color.web("#aad3df");
            redraw();
        });
    }


    public void initializeZoomLevel(Bound bound) {
        initialZoomLevel = DistanceUtil.distance
                (-bound.getMinLat(), bound.getMinLon() / 0.56, -bound.getMinLat(), bound.getMaxLon() / 0.56);
    }


    public void start() {
        initializeZoomLevel(model.getMapBound());
        setUpApplication();
        stage.show();
    }

    public void initialize() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/UIv2.fxml"));
            Parent root = fxmlLoader.load();
            controller = fxmlLoader.getController();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Map of Denmark");

            //Random Color Listener:
            randomColorBoolean.bind(controller.getRandomColor().selectedProperty());
            randomColorBoolean.addListener((obs, oldVal, newVal) -> redraw());

            //LeftPane Listener:
            controller.getLeftPane().setOnMouseEntered(e -> {
                controller.getLeftPane().setOpacity(1);
            });
            controller.getLeftPane().setOnMouseExited(e -> {
                controller.getLeftPane().setOpacity(0.2);
            });

            //hideLeftPane Listener:
            controller.getHideLeftPane().selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                controller.getLeftPane().setVisible(!isSelected);
                controller.getLeftPane().setManaged(!isSelected);
            });

            //mapCanvas Listener - Pins:
            controller.getMapCanvas().setOnMouseClicked(e -> {
                System.out.println("Canvas clicked");
                if (placePins == true) {
                    System.out.println("Placing pin!");
                    double clickX = e.getX();
                    double clickY = e.getY();
                    Point2D.Float point = canvasToLatLon(clickX, clickY);
                    System.out.println(point);

                    Pin p = new Pin(randomColor(), point, gc, this);
                    pinList.add(p);
                    redraw();
                }
            });

            //hidePins Listener:
            controller.getHidePins().selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                showPins = !isSelected;
                redraw();
            });

            //deletePins Listener:
            controller.getDeletePins().setOnAction(e -> {
                pinList.clear();
                redraw();
            });


            //deleteLastPin Listener:
            controller.getDeleteLastPin().setOnAction(e -> {
                pinList.remove(pinList.size() - 1);
                redraw();
            });

            //placePin Listener:
            controller.getPlacePins().selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                placePins = isSelected;
                if (placePins) {
                    controller.getMapCanvas().setCursor(Cursor.CROSSHAIR);
                } else {
                    controller.getMapCanvas().setCursor(Cursor.DEFAULT);
                }
                System.out.println("placePins = " + placePins);

            });

            //getRouteButton Listener:
            controller.getRouteMenu().setOnMouseClicked(e -> {
                findRoute();

            });

            //Transportation Listener:
            // Bicycle toggle
            controller.getTransportModeBicycle().selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (suppressTransportChange) return;

                suppressTransportChange = true;

                if (isSelected) {
                    controller.getTransportModeWalking().setSelected(false);
                    controller.getTransportModeCar().setSelected(false);
                    transportOption = TransportOption.BIKE;
                } else if (transportOption == TransportOption.BIKE) {
                    transportOption = null;
                }

                suppressTransportChange = false;
            });

            // Walking toggle
            controller.getTransportModeWalking().selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (suppressTransportChange) return;

                suppressTransportChange = true;

                if (isSelected) {
                    controller.getTransportModeBicycle().setSelected(false);
                    controller.getTransportModeCar().setSelected(false);
                    transportOption = TransportOption.WALK;
                } else if (transportOption == TransportOption.WALK) {
                    transportOption = null;
                }

                suppressTransportChange = false;
            });

            controller.getTransportModeCar().selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (suppressTransportChange) return;

                suppressTransportChange = true;

                if (isSelected) {
                    controller.getTransportModeWalking().setSelected(false);
                    controller.getTransportModeBicycle().setSelected(false);
                    transportOption = TransportOption.CAR;
                } else if (transportOption == TransportOption.CAR) {
                    transportOption = null;
                }
                suppressTransportChange = false;
            });

            // Setup hover info
            hoverTimer = new PauseTransition(Duration.seconds(2));
            fadeIn = new FadeTransition(Duration.millis(300), controller.getHoverInfoLabel());
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            controller.getMapCanvas().setOnMouseMoved(e -> {
                if (e.isPrimaryButtonDown()) {
                    hoverTimer.stop();
                    controller.getHoverInfoLabel().setVisible(false);
                    return;
                }

                hoverTimer.stop();
                controller.getHoverInfoLabel().setVisible(false);

                hoverTimer.setOnFinished(ev -> {
                    double x = e.getX() + 15;
                    double y = e.getY() - 25;
                    Point2D.Float geo = canvasToLatLon(e.getX(), e.getY());
                    String nearestWayName = model.getNearestRoad(geo).getName();

                    if (nearestWayName != null) {
                        controller.getHoverInfoLabel().setText("Vej: " + nearestWayName);

                        // Spejlvend hvis ingen plads til højre
                        if (x + controller.getHoverInfoLabel().getWidth() > controller.getMapCanvas().getWidth()) {
                            x = e.getX() - controller.getHoverInfoLabel().getWidth() - 15;
                        }

                        if (y < 0) {
                            y = 5;
                        }

                        controller.getHoverInfoLabel().setLayoutX(x);
                        controller.getHoverInfoLabel().setLayoutY(y);
                        controller.getHoverInfoLabel().setOpacity(0);
                        controller.getHoverInfoLabel().setVisible(true);
                        fadeIn.playFromStart();

                    }
                });

                hoverTimer.playFromStart();
            });



        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setUpApplication() {
        gc = controller.getMapCanvas().getGraphicsContext2D();
        ui = new UI(controller, model);

        controller.getMapCanvas().widthProperty().bind(controller.getMapCanvasPane().widthProperty());
        controller.getMapCanvas().heightProperty().bind(controller.getMapCanvasPane().heightProperty());

        //redraw on resize
        controller.getMapCanvas().widthProperty().addListener(e -> redraw());
        controller.getMapCanvas().heightProperty().addListener(e -> redraw());

        //draw once
        gc.setFill(waterColor);
        redraw();
    }


    public void redraw() {
        if (controller.getMapCanvas().getWidth() <= 0 || controller.getMapCanvas().getHeight() <= 0) {
            return;
        }

        //setup graphic context
        gc.setTransform(new Affine());
        gc.setFill(waterColor);
        gc.fillRect(0, 0, controller.getMapCanvas().getWidth(), controller.getMapCanvas().getHeight());

        gc.setTransform(trans);
        gc.setLineWidth(1 / Math.sqrt(trans.determinant()));
        System.out.println(getZoomLevel(getCurrentZoom(totalZoomFactor)));

        for (ElementTypes elementType : ElementTypes.values()) {

            if (elementType.layer > getZoomLevel(getCurrentZoom(totalZoomFactor)) || model.getWayMap().get(elementType) == null)
                continue;

            KDTree<Way> kdTree = model.getWayMap().get(elementType);

            double baseWidth = 1 / Math.sqrt(trans.determinant()) * elementType.width;
            double lineWidth = elementType.width >= 2 ? Math.max(baseWidth, 0.08) : baseWidth;
            gc.setLineWidth(lineWidth);

            List<Way> visibleWays = kdTree.rangeSearch(getCurrentBound());

            for (Way way : visibleWays) {
                way.draw(gc, model.getMapBound(), elementType, nodeDecimationInterval);
            }

            if (route != null) {
                for (Road road : route) {
                    road.draw(gc, model.getMapBound(), ElementTypes.ROUTE);
                }
            }

        }

        if (showPins) {
            for (Pin p : pinList) {
                p.drawPin();
            }
        }
        ui.drawZoomIndicator(getCurrentZoom(totalZoomFactor), controller.getMapCanvas().getWidth());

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

            javafx.geometry.Point2D pivotInWorld = controller.getMapCanvas().getLocalToParentTransform().inverseTransform(mouseX, mouseY);

            trans.prependTranslation(-pivotInWorld.getX(), -pivotInWorld.getY());
            trans.prependScale(zoomFactor, zoomFactor);
            trans.prependTranslation(pivotInWorld.getX(), pivotInWorld.getY());
            redraw();

        } catch (NonInvertibleTransformException e) {
            System.err.println("Zoom failed: " + e.getMessage());
        }
    }

    public Bound getCurrentBound() {
        double padding = 0; // adjust as needed for debugging

        double clampedPaddingX = Math.min(padding, controller.getMapCanvas().getWidth() / 2);
        double clampedPaddingY = Math.min(padding, controller.getMapCanvas().getHeight() / 2);

        Point2D.Float topLeft = canvasToLatLon(clampedPaddingX, clampedPaddingY);
        Point2D.Float bottomRight = canvasToLatLon(controller.getMapCanvas().getWidth() - clampedPaddingX, controller.getMapCanvas().getHeight() - clampedPaddingY);

        Bound screenBound = new Bound();
        screenBound.setLat(topLeft.y);
        screenBound.setLat(bottomRight.y);
        screenBound.setLon(topLeft.x);
        screenBound.setLon(bottomRight.x);

        return screenBound;
    }


    public Point2D.Float canvasToLatLon(double canvasX, double canvasY) {
        // Convert from view coordinates to base canvas coordinates
        javafx.geometry.Point2D baseCoords;
        try {
            baseCoords = trans.inverseTransform(canvasX, canvasY); // FIXED!
        } catch (NonInvertibleTransformException e) {
            System.err.println("Transform failed: " + e.getMessage());
            return new Point2D.Float();
        }

        // Calculate scale factors based on canvas and map dimensions
        double scaleX = controller.getMapCanvas().getWidth() / (model.getMapBound().getMaxLon() - model.getMapBound().getMinLon());
        double scaleY = controller.getMapCanvas().getHeight() / (model.getMapBound().getMaxLat() - model.getMapBound().getMinLat());

        double scale = Math.min(scaleX, scaleY);

        double offsetX = (controller.getMapCanvas().getWidth() - (model.getMapBound().getMaxLon() - model.getMapBound().getMinLon()) * scale) / 2;
        double offsetY = (controller.getMapCanvas().getHeight() - (model.getMapBound().getMaxLat() - model.getMapBound().getMinLat()) * scale) / 2;

        double longitude = model.getMapBound().getMaxLon() - (baseCoords.getX() - offsetX) / scale;
        double latitude = model.getMapBound().getMinLat() + (baseCoords.getY() - offsetY) / scale; // FIXED

        return new Point2D.Float((float) longitude, (float) latitude);
    }

    public double getCurrentZoom(double totalZoomFactor) {
        return initialZoomLevel / totalZoomFactor;
    }

    public Point2D.Float geoLocationToCanvas(Point2D.Float geoPoint) {
        double scaleX = controller.getMapCanvas().getWidth() / (model.getMapBound().getMaxLon() - model.getMapBound().getMinLon());
        double scaleY = controller.getMapCanvas().getHeight() / (model.getMapBound().getMaxLat() - model.getMapBound().getMinLat());
        double scale = Math.min(scaleX, scaleY);

        double offsetX = (controller.getMapCanvas().getWidth() - (model.getMapBound().getMaxLon() - model.getMapBound().getMinLon()) * scale) / 2;
        double offsetY = (controller.getMapCanvas().getHeight() - (model.getMapBound().getMaxLat() - model.getMapBound().getMinLat()) * scale) / 2;

        double baseX = offsetX + (model.getMapBound().getMaxLon() - geoPoint.x) * scale;
        double baseY = offsetY + (geoPoint.y - model.getMapBound().getMinLat()) * scale;

        return new Point2D.Float((float) baseX, (float) baseY);
    }

    // OSM zoom levels: https://wiki.openstreetmap.org/wiki/Zoom_levels
    public int getZoomLevel(double currentZoomLevel) {
        if (currentZoomLevel <= 0.01) {
            return 20;
        } else if (currentZoomLevel <= 0.5) {
            return 19;
        } else if (currentZoomLevel <= 1) {
            return 18;
        } else if (currentZoomLevel <= 2) {
            return 17;
        } else if (currentZoomLevel <= 5) {
            nodeDecimationInterval = 1;
            return 16;
        } else if (currentZoomLevel <= 10) {
            nodeDecimationInterval = 1;
            return 15;
        } else if (currentZoomLevel <= 25) {
            nodeDecimationInterval = 5;
            return 14;
        } else if (currentZoomLevel <= 50) {
            nodeDecimationInterval = 10;
            return 13;
        } else if (currentZoomLevel <= 100) {
            nodeDecimationInterval = 50;
            return 12;
        } else if (currentZoomLevel <= 200) {
            nodeDecimationInterval = 75;
            return 11;
        } else if (currentZoomLevel <= 400) {
            return 10;
        } else if (currentZoomLevel <= 800) {
            return 9;
        } else {
            return 8;
        }

    }

    //Random Color
    public Color randomColor() {
        int r = rand.nextInt(255);
        int g = rand.nextInt(255);
        int b = rand.nextInt(255);
        return Color.rgb(r, g, b);
    }

    //Getters
    public Canvas getMapCanvas() {
        return controller.getMapCanvas();
    }

    public double getTotalZoomFactor() {
        return totalZoomFactor;
    }

    public void findRoute() {
        Address[] addressFromTo = ui.getAddresses();
        if (addressFromTo[0] == null || addressFromTo[1] == null) return;

        //delete this when ui is updated
        Address[] temp = new Address[3];
        temp[0] = addressFromTo[0];
        temp[1] = tempAddress;
        temp[2] = addressFromTo[1];
        addressFromTo = temp;

        if(transportOption == null) {
            transportOption = TransportOption.CAR;
        }

        Pathfinder pathfinder;

        if (addressFromTo.length > 2) {
            Address[][] newAdd = subAdd(addressFromTo);
            Stack<Road> path = new Stack<>();

            for (int i = 0; i < newAdd.length; i++) {
                pathfinder = model.pathfind(newAdd[i], transportOption);
                for (Road r : pathfinder.pathTo()) {
                    path.push(r);
                }
            }

            drawRoute(path);

            tempAddress = null;

        } else {
            pathfinder = model.pathfind(addressFromTo, transportOption);
            drawRoute(pathfinder.pathTo());
        }
    }

    public void drawRoute(Iterable<Road> iterator) {
        route = iterator;
        if (route == null) {
            System.out.println("No route found");
        }
        redraw();
    }

    private Address[][] subAdd(Address[] addresses) {
        Address[][] newAdd = new Address[addresses.length - 1][2];

        for (int i = 0; i < addresses.length - 1; i++) {
            newAdd[i][0] = addresses[i];
            newAdd[i][1] = addresses[i + 1];
        }

        return newAdd;
    }

    //delete this when ui is updated
    private static Address tempAddress;
    public static void tempAdd(Address address) {
        if (tempAddress != null) return;
        tempAddress = address;
    }
}


