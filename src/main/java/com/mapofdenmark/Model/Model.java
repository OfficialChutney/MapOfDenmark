package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.OSMReader;


public class Model {

    private OSMReader reader;

    public Model() throws Exception {
        String filePath = "C:\\Users\\noah8\\Documents\\denmark-latest.osm";
//        String filePath = "./src/main/resources/data.obj";
        OSMReader reader = new OSMReader();
        this.reader = reader;
        reader.readFile(filePath);
    }


    public ContentWrapper getContentWrapper() {
        return reader.getContentWrapper();
    }
}
