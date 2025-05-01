package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.Pathfinder;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.*;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import com.mapofdenmark.View.Controllers.LoadingController;
import com.mapofdenmark.View.Pin;
import com.mapofdenmark.View.SearchBar;
import com.mapofdenmark.View.View;
import javafx.application.Platform;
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

    public EnumMap<ElementTypes, KDTree<Way>> getWayMap() {
        return wayMap;
    }

    public Pathfinder pathfind(Address[] addressFromTo, TransportOption transportOption) {
        return new Pathfinder(graph, addressFromTo, transportOption);
    }

    public String getFilename() {
        String nameWithExtension = Paths.get(filename).getFileName().toString();
        return nameWithExtension.substring(0, nameWithExtension.lastIndexOf('.'));
    }
    public void requestHoverRoadName(Point2D.Float queryPoint) {
        view.setHoverRoadName(graph.getNearestRoadName(queryPoint));
    }

    public void addPin(Pin pin) {
        pinList.add(pin);
        requestRedraw();
    }

    public void deletePins() {
        pinList.clear();
        requestRedraw();
    }

    public void deleteLastPin() {
        if (!pinList.isEmpty()) {
            pinList.remove(pinList.size() - 1);
            requestRedraw();
        }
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
        view.redraw(wayMap, placeMap, pinList, routePinList, route);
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
            Address[][] newAdd = subAdd(addressFromTo);
            List<Road> path = new LinkedList<>();

            for (int i = 0; i < newAdd.length; i++) {
                pathfinder = pathfind(newAdd[i], transportOption);
                for (int j = pathfinder.pathTo().size(); j > 0; j--) {
                    path.add(pathfinder.pathTo().get(j - 1));
                }
            }
            route = flip(path);
            view.setDirectionsPane(route);
            requestRedraw();
        } else {
            pathfinder = pathfind(addressFromTo, transportOption);
            route = pathfinder.pathTo();
            view.setDirectionsPane(route);
            requestRedraw();
        }
    }

    private void clearRoutePins() {
        routePinList.clear();
    }

    private void placeRoutePins(Address[] addresses) {
        for(Address address : addresses){
            Point2D.Float startPoint = new Point2D.Float((float) address.getX(), (float) address.getY());
            routePinList.add(new Pin(startPoint, Color.hsb(240, 0.5, 1)));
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
