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
import javafx.application.Platform;

import java.awt.geom.Point2D;
import java.nio.file.Paths;
import java.util.EnumMap;


public class Model {

    private OSMReader reader;
    private InvertedIndexWithTST addressMap;
    private EnumMap<ElementTypes, KDTree<Way>> wayMap;
    private EnumMap<ElementTypes, KDTree<Place>> placeMap;
    private Bound mapBound;
    private Controller controller;
    private Graph graph;
    private String filename;

    public Model(Controller controller) {
        this.controller = controller;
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
            graph = contentWrapper.getGraph();
            placeMap = contentWrapper.getPlaceMap();
            StringDictionary.setReverseAlphabet(contentWrapper.getReverseAlphabet());
            StringDictionary.setAlphabet(contentWrapper.getAlphabet());
            controller.parsingDone(getFilename());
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

    public Pathfinder pathfind(Address[] addressFromTo, TransportOption transportOption, boolean firstPath) {
        return new Pathfinder(graph, addressFromTo, transportOption, firstPath);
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

}
