package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.Model.Parsing.Way;

import java.util.ArrayList;
import java.util.EnumMap;

public class Model {

    private static float minLon;
    private static float MaxLon;
    private static float minLat;
    private static float MaxLat;
    private static EnumMap<ElementTypes, ArrayList<Way>> enumMap;


    public Model() throws Exception {
            String filePath = "./src/main/resources/denmark-latest.osm";
            OSMReader reader = new OSMReader();
            reader.loadOSM(filePath);
    }

    public static void setMinLon(float minLon) {
        Model.minLon = minLon;
    }

    public static void setMaxLon(float maxLon) {
        MaxLon = maxLon;
    }

    public static void setMinLat(float minLat) {
        Model.minLat = minLat;
    }

    public static void setMaxLat(float maxLat) {
        MaxLat = maxLat;
    }

    public static void setEnumMap(EnumMap<ElementTypes, ArrayList<Way>> enumMap) {
        Model.enumMap = enumMap;
    }

    public static EnumMap<ElementTypes, ArrayList<Way>> getEnumMap() {
        return enumMap;
    }
}
