package com.mapofdenmark.Model;

import com.mapofdenmark.Controller.Controller;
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

    public Bound getMapBound() {
        return mapBound;
    }

    public EnumMap<ElementTypes, KDTree<Way>> getWayMap() {
        return wayMap;
    }

    public InvertedIndexWithTST getAddressMap() {
        return addressMap;
    }

    public Pathfinder pathfind(Address[] addressFromTo, TransportOption transportOption) {
        return new Pathfinder(graph, addressFromTo, transportOption);
    }

    public String getNearestRoadName(Point2D.Float queryPoint) {
        return graph.getNearestRoadName(queryPoint);
    }

    public String getFilename() {
        String nameWithExtension = Paths.get(filename).getFileName().toString();
        return nameWithExtension.substring(0, nameWithExtension.lastIndexOf('.'));
    }

    public EnumMap<ElementTypes, KDTree<Place>> getPlaceMap() {
        return placeMap;
    }

    public void requestHoverRoadName(Point2D.Float queryPoint) {
        view.setHoverRoadName(graph.getNearestRoadName(queryPoint));
    }

    public void addPin(Pin pin) {
        pinList.add(pin);
        redraw();
    }

    public void deletePins() {
        pinList.clear();
        redraw();
    }

    public void deleteLastPin() {
        if (!pinList.isEmpty()) {
            pinList.remove(pinList.size() - 1);
            redraw();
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

}
