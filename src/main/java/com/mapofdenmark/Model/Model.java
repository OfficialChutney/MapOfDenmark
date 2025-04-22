package com.mapofdenmark.Model;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import com.mapofdenmark.View.Controllers.LauncherController;
import com.mapofdenmark.View.Controllers.LoadingController;
import javafx.application.Platform;

import java.util.EnumMap;


public class Model {

    private OSMReader reader;
    private InvertedIndexWithTST addressMap;
    private EnumMap<ElementTypes, KDTree<Way>> wayMap;
    private Bound mapBound;
    private Controller controller;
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
            controller.parsingDone();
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

    public String getFilename() {

        String[] directories = filename.split("/");
        String last = directories[directories.length - 1];
        System.out.println(last);
        return last.substring(0, last.length() - 4);
    }

}

