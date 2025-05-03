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

import java.awt.geom.Point2D;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.List;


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

    public Model(View view) {
        this.view = view;
    }


    public void startParsing(LoadingController lc, String file) {
        reader = new OSMReader(lc, file, this);
        reader.start();
        filename = file;
    }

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

    public Pathfinder pathfind(Address[] addressFromTo, TransportOption transportOption) {
        return new Pathfinder(graph, addressFromTo, transportOption);
    }

    public String getFilename() {
        String nameWithExtension = Paths.get(filename).getFileName().toString();
        return nameWithExtension.substring(0, nameWithExtension.lastIndexOf('.'));
    }
    public void requestHoverRoadName(Point2D.Float queryPoint, double screenX, double screenY, Bound mapBound, Canvas mapCanvas, double zoomFactor) {
        Road road = graph.getNearestRoad(queryPoint);
        System.out.println(zoomFactor);

        if(!pinList.isEmpty() || !routePinList.isEmpty()) {


            double distanceToNearestPin = Double.POSITIVE_INFINITY;

            Pair<Double, Pin> closestPinPair = nearestPin(pinList, distanceToNearestPin, queryPoint);

            Pin closestPin = closestPinPair.getRight();
            distanceToNearestPin = closestPinPair.getLeft();

            closestPinPair = nearestPin(routePinList, distanceToNearestPin, queryPoint);

            if (closestPinPair.getRight() != null) {
                closestPin = closestPinPair.getRight();
            }

            Point2D mouseCoordPoint = new Point2D.Double(screenX, screenY);

            double distanceToPixelRoad = MapUtil.geoLocationToCanvas(road.getFirstNode(), mapBound, mapCanvas).distance(mouseCoordPoint);
            double distanceToPixelPin = MapUtil.geoLocationToCanvas(closestPin, mapBound, mapCanvas).distance(mouseCoordPoint);

            double offsetZoom = Math.min(40.0, zoomFactor);

            if (distanceToPixelRoad + offsetZoom > distanceToPixelPin) {
                view.setHoverElementName("Pin: " + closestPin.getName());
                return;
            }
        }
        view.setHoverElementName("Road: " + road.getName());


    }

    public Pair<Double, Pin> nearestPin(List<Pin> pins, double distanceToNearestPin, Point2D.Float queryPoint) {

        Pin nearestPin = null;
        for (Pin pin : pins) {
            double distance = DistanceUtil.distance(queryPoint, pin);
            if(distanceToNearestPin > distance) {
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

    public void updateSearchResults(SearchBar bar, String input) {
        if (input.length() < 3) {
            // Do not suggest for short input
            return;
        }

        List<Address> results = addressMap.autoCompleteSearch(removeCommas(input), 5);
        bar.updateSearchResults(results);


    }

    /**
     * Removes all commas from the input string to normalize search terms.
     *
     * @param input the string to sanitize
     * @return a new string without commas, or null if the input was null
     */
    public String removeCommas(String input) {
        return (input == null) ? null : input.replace(",", "");
    }

    public void requestRedraw() {
        requestRedraw(null);
    }


    public void requestRedraw(Bound bound) {
        view.redraw(wayMap, placeMap, pinList, routePinList, route, bound);
    }

    /**
     * Finds and draws a route between two addresses. Defaults to CAR if none selected.
     */
    public void findRoute(TransportOption transportOption, Address[] addressFromTo) {
        System.out.println("Finding route ...");
        if (addressFromTo[0] == null || addressFromTo[1] == null) return;

        clearRoutePins();
        placeRoutePins(addressFromTo);

        if (transportOption == null) {
            transportOption = TransportOption.CAR;
        }

        Pathfinder pathfinder;

        if (addressFromTo.length > 2) {
            Bound newPathBound = new Bound();
            Address[][] newAdd = subAdd(addressFromTo);
            List<Road> path = new LinkedList<>();

            for (int i = 0; i < newAdd.length; i++) {
                pathfinder = pathfind(newAdd[i], transportOption);
                Pair<Bound, List<Road>> pathTo = pathfinder.pathTo();
                newPathBound.updateBound(pathTo.getLeft());
                for (int j = pathTo.getRight().size(); j > 0; j--) {
                    path.add(pathTo.getRight().get(j - 1));
                }
            }
            route = flip(path);
            view.setDirectionsPane(route);
            requestRedraw(newPathBound);
        } else {
            pathfinder = pathfind(addressFromTo, transportOption);
            Pair<Bound, List<Road>> pathTo = pathfinder.pathTo();
            route = pathTo.getRight();
            view.setDirectionsPane(route);
            requestRedraw(pathTo.getLeft());
        }
    }

    private void clearRoutePins() {
        routePinList.clear();
    }

    private void placeRoutePins(Address[] addresses) {
        for(Address address : addresses){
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

    private List<Road> flip (List<Road> roads) {
        LinkedList<Road> flipped = new LinkedList<>();
        for (Road r : roads) flipped.addFirst(r);
        return flipped;
    }



}
