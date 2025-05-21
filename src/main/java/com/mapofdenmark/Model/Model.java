package com.mapofdenmark.Model;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.ADT.StringDictionary;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Place;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.Pathfinder;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.*;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import com.mapofdenmark.Controller.UIControllers.LoadingController;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Utility.MapUtil;
import com.mapofdenmark.View.Pin;
import com.mapofdenmark.View.SearchBar;
import com.mapofdenmark.View.View;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;

import java.awt.geom.Point2D;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;


public class Model {

    private OSMReader reader;
    private InvertedIndexWithTST addressMap;
    private EnumMap<ElementTypes, KDTree<Way>> wayMap;
    private EnumMap<ElementTypes, KDTree<Place>> placeMap;
    private Bound mapBound;
    private View view;
    private Graph graph;
    private String filename;
    private final List<Pin> pinList = new ArrayList<>();
    private final List<Pin> routePinList = new ArrayList<>();
    private List<Road> route = null;
    private boolean visualizeNearestSearch;
    private boolean visualizeDjikstra;

    /**
     * Initialize the model with the given view interface.
     *
     * @param view the View instance for rendering updates and user interactions
     */
    public Model(View view) {
        this.view = view;
    }

    /**
     * Begin parsing the specified map file on a background thread.
     * Resets visualization flags and stores the file name for later reference.
     *
     * @param lc   controller for displaying parsing progress in the UI
     * @param file path to the map data (OSM, OBJ, or ZIP)
     */
    public void startParsing(LoadingController lc, String file) {
        reader = new OSMReader(lc, file, this);
        reader.start();
        filename = file;
        visualizeNearestSearch = false;
        visualizeDjikstra = false;
    }

    /**
     * Callback invoked when parsing completes. Updates all model data and
     * triggers the view to refresh on the JavaFX application thread.
     *
     * @param contentWrapper encapsulates spatial, textual, and graph data structures
     */
    public void parsingDone(ContentWrapper contentWrapper) {
        Platform.runLater(() -> {
            wayMap = contentWrapper.getEnumMap();
            addressMap = contentWrapper.getInvertedIndexMap();
            mapBound = contentWrapper.getBound();
            view.setMapBound(mapBound);
            graph = contentWrapper.getGraph();
            placeMap = contentWrapper.getPlaceMap();
            StringDictionary.setReverseAlphabet(contentWrapper.getReverseAlphabet());
            StringDictionary.setAlphabet(contentWrapper.getAlphabet());
            view.parsingDone(getFilename());
        });
    }

    /**
     * Enable or disable nearest-road highlighting. Request a redraw if turning off.
     *
     * @param visualizeNearestSearch true to show nearest-road debug, false to hide
     */
    public void setVisualizeNearestSearch(boolean visualizeNearestSearch) {
        this.visualizeNearestSearch = visualizeNearestSearch;
        if (!visualizeNearestSearch) {
            requestRedraw();
        }
    }

    /**
     * Toggle Dijkstra pathfinding visualization.
     *
     * @param visualizeDjikstra true to animate search steps, false for immediate results
     */
    public void setVisualizeDjikstra(boolean visualizeDjikstra) {
        this.visualizeDjikstra = visualizeDjikstra;
    }

    /**
     * Create a Pathfinder for the given addresses and transport option.
     *
     * @param addressFromTo array of start, end, and optional intermediate addresses
     * @param transportOption travel mode (CAR, BIKE, or WALK)
     * @return new Pathfinder instance ready to compute routes
     */
    public Pathfinder pathfind(Address[] addressFromTo, TransportOption transportOption) {
        Pathfinder pathfinder = new Pathfinder(graph, addressFromTo, transportOption, visualizeDjikstra);
        return pathfinder;
    }

    /**
     * Extracts the base name (without extension) from the provided file path.
     *
     * @return filename used in the UI title
     */
    public String getFilename() {
        String nameWithExtension = Paths.get(filename).getFileName().toString();
        return nameWithExtension.substring(0, nameWithExtension.lastIndexOf('.'));
    }

    /**
     * Determine and display the name of the element under the cursor,
     * giving precedence to pins over roads when close enough.
     *
     * @param queryPoint   geographic coordinates of cursor
     * @param screenX      horizontal screen position
     * @param screenY      vertical screen position
     * @param mapCanvas    map canvas reference for coordinate conversion
     * @param currentBound current map bounds in view
     */
    public void requestHoverRoadName(Point2D.Float queryPoint, double screenX, double screenY, Canvas mapCanvas, Bound currentBound) {
        if (!pinList.isEmpty() || !routePinList.isEmpty()) {
            double distanceToNearestPin = Double.POSITIVE_INFINITY;

            Pair<Double, Pin> closestPinPair = nearestPin(pinList, distanceToNearestPin, queryPoint);

            Pin closestPin = closestPinPair.getRight();
            distanceToNearestPin = closestPinPair.getLeft();

            closestPinPair = nearestPin(routePinList, distanceToNearestPin, queryPoint);

            if (closestPinPair.getRight() != null) {
                closestPin = closestPinPair.getRight();
            }

            Point2D mouseCoordPoint = new Point2D.Double(screenX, screenY);

            Point2D.Float pinAsCoords = MapUtil.geoLocationToCanvas(closestPin, currentBound, mapCanvas);

            Bound pinBound = new Bound(pinAsCoords.x - 10, pinAsCoords.y - 40, pinAsCoords.x + 10, pinAsCoords.y + 5);

            if (DistanceUtil.isInsideBox(mouseCoordPoint, pinBound)) {
                view.setHoverElementName("Pin: " + closestPin.getName());
                return;
            }
        }
        view.setHoverElementName("Road: " + graph.getNearestRoad(queryPoint).getName());
    }

    /**
     * Find the closest Pin in a collection to the query point.
     *
     * @param pins       list of pins to search
     * @param distanceToNearestPin initial best distance threshold
     * @param queryPoint geographic point for comparison
     * @return pair of minimum distance and corresponding Pin (null if none)
     */
    public Pair<Double, Pin> nearestPin(List<Pin> pins, double distanceToNearestPin, Point2D.Float queryPoint) {

        Pin nearestPin = null;
        for (Pin pin : pins) {
            double distance = DistanceUtil.distance(queryPoint, pin);
            if (distanceToNearestPin > distance) {
                distanceToNearestPin = distance;
                nearestPin = pin;
            }
        }

        return new Pair<>(distanceToNearestPin, nearestPin);
    }

    public void addPin(Pin pin) {
        pinList.add(pin);
        requestRedraw();
    }

    public void removePin(Pin pin) {
        pinList.remove(pin);
        requestRedraw();
    }

    public void deleteAllPins() {
        pinList.clear();
        requestRedraw();
    }


    /**
     * Asynchronously fetch autocomplete results for an address query.
     * Uses runLater to update the UI on JavaFX thread.
     *
     * @param bar   search bar widget to update suggestions
     * @param input raw query input from user
     */
    public void updateSearchResults(SearchBar bar, String input) {
        if (input.length() < 3 && !bar.isSearching()) {
            return;
        }

        bar.setSearching(true);

        final String query = input;


        Executor fxExecutor = Platform::runLater;

        CompletableFuture
                .supplyAsync(() -> addressMap.autoCompleteSearch(removeCommas(query), 5))
                .thenAcceptAsync(results -> {
                    bar.updateSearchResults(results);
                }, fxExecutor)
                .exceptionally(ex -> {
                    fxExecutor.execute(() -> bar.setSearching(false));
                    return null;
                });
    }


    /**
     * Remove commas from a string to standardize search terms.
     *
     * @param input raw text, may be null
     * @return sanitized text without commas, or null if input was null
     */
    public String removeCommas(String input) {
        return (input == null) ? null : input.replace(",", "");
    }

    public void requestRedraw() {
        requestRedraw(null);
    }

    public void requestRedraw(Bound bound) {
        requestRedraw(bound, false);
    }

    /**
     * Redraw the map view with optional path and bound parameters.
     *
     * @param bound      geographic bound to focus, or null for default
     * @param djikstraRun if true, show intermediate search steps
     */
    public void requestRedraw(Bound bound, boolean djikstraRun) {
        if (djikstraRun) {
            view.redraw(wayMap, placeMap, pinList, routePinList, null, bound);
        } else {
            view.redraw(wayMap, placeMap, pinList, routePinList, route, bound);
        }
    }

    /**
     * Show the nearest road debug overlay if enabled.
     *
     * @param x        screen X coordinate of cursor
     * @param y        screen Y coordinate of cursor
     * @param mapCanvas   map canvas reference
     * @param transform current canvas-to-world transform
     */
    public void requestNearestRoadDraw(double x, double y, Canvas mapCanvas, Affine transform) {
        if (visualizeNearestSearch) {
            requestRedraw();
            view.drawRoadDebug(graph.getNearestRoad(MapUtil.canvasToLatLon(x, y, mapBound, mapCanvas, transform)));
        }
    }

    /**
     * Compute a route (single or multi-leg) off the JavaFX thread,
     * then render and display turn-by-turn directions.
     *
     * @param transportOption chosen travel mode (defaults to CAR)
     * @param addressFromTo   array of origin, optional waypoints, and destination
     */
    public void findRoute(TransportOption transportOption, Address[] addressFromTo) {
        System.out.println("Finding route ...");
        if (transportOption == null) {
            transportOption = TransportOption.CAR;
        }

        final TransportOption finalTransport = transportOption;

        Thread thread = new Thread(() -> {
            if (addressFromTo[0] == null || addressFromTo[1] == null) return;

            try {
                clearRoutePins();
                placeRoutePins(addressFromTo);


                Pathfinder pathfinder;

                if (addressFromTo.length > 2) {
                    Bound newPathBound = new Bound();
                    Address[][] newAdd = subAdd(addressFromTo);
                    List<Road> path = new LinkedList<>();

                    List<List<Road>> visited = new LinkedList<>();
                    List<List<Road>> visitedBack = new LinkedList<>();

                    for (int i = 0; i < newAdd.length; i++) {
                        pathfinder = pathfind(newAdd[i], finalTransport);
                        Pair<Bound, List<Road>> pathTo = pathfinder.pathTo();
                        newPathBound.updateBound(pathTo.getLeft());

                        if (visualizeDjikstra) {
                            visited.add(pathfinder.getVisitedList());
                            visitedBack.add(pathfinder.getVisitedBackList());
                        }


                        for (int j = pathTo.getRight().size(); j > 0; j--) {
                            path.add(pathTo.getRight().get(j - 1));
                        }
                    }
                    route = flip(path);

                    if (visualizeDjikstra) {
                        System.out.println("Called in model");
                        view.redraw(wayMap, placeMap, pinList, routePinList, null, newPathBound);
                        view.performDijkstraDebug(visited, visitedBack, newPathBound, routePinList);
                        requestRedraw(newPathBound, true);
                    } else {
                        requestRedraw(newPathBound);
                    }

                    view.setDirectionsPane(route);


                } else {

                    pathfinder = pathfind(addressFromTo, finalTransport);
                    Pair<Bound, List<Road>> pathTo = pathfinder.pathTo();
                    route = pathTo.getRight();

                    if (visualizeDjikstra) {
                        System.out.println("Called in model");
                        view.redraw(wayMap, placeMap, pinList, routePinList, null, pathTo.getLeft());
                        view.performDijkstraDebug(new LinkedList<>(List.of(pathfinder.getVisitedList())), new LinkedList<>(List.of(pathfinder.getVisitedBackList())), pathTo.getLeft(), routePinList);
                        requestRedraw(pathTo.getLeft(), true);
                    } else {
                        requestRedraw(pathTo.getLeft());

                    }
                    view.setDirectionsPane(route);

                }
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
                view.noPathFound();
                route = null;
                routePinList.clear();
                requestRedraw();
            }
        });

        thread.setDaemon(true);
        Platform.runLater(thread);
    }

    private void clearRoutePins() {
        routePinList.clear();
    }

    private void placeRoutePins(Address[] addresses) {
        for (Address address : addresses) {
            Point2D.Float startPoint = new Point2D.Float((float) address.getX(), (float) address.getY());
            routePinList.add(new Pin(startPoint, Color.hsb(240, 0.5, 1), address.toString()));
        }
    }

    private Address[][] subAdd(Address[] addresses) {
        Address[][] newAdd = new Address[addresses.length - 1][2];

        for (int i = 0; i < addresses.length - 1; i++) {
            newAdd[i][0] = addresses[i];
            newAdd[i][1] = addresses[i + 1];
        }

        return newAdd;
    }

    private List<Road> flip(List<Road> roads) {
        LinkedList<Road> flipped = new LinkedList<>();
        for (Road r : roads) flipped.addFirst(r);
        return flipped;
    }
}
