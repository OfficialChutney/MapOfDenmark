package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.Model.Parsing.Way;

import java.util.ArrayList;
import java.util.EnumMap;

public class Model {

    private static EnumMap<ElementTypes, ArrayList<Way>> enumMap;


    public Model() throws Exception {
        String filePath = "C:\\Users\\noah8\\Documents\\denmark-latest.osm";
        OSMReader reader = new OSMReader();
        reader.loadOSM(filePath);
    }
}
