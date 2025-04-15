package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.Model.Parsing.Way;

import java.util.ArrayList;
import java.util.EnumMap;

public class Model {

    private OSMReader reader;

    public Model() throws Exception {
        String filePath = "C:\\Users\\noah8\\Documents\\bornholm.osm";
//        String filePath = "./src/main/resources/data.obj";
        OSMReader reader = new OSMReader();
        this.reader = reader;
        reader.readFile(filePath);
    }


    public ContentWrapper getContentWrapper() {
        return reader.getContentWrapper();
    }
}
