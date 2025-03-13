package com.mapofdenmark;

import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.ElementWrapper;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.OSMParser;

public class Main {

    public static void main(String[] args) throws Exception {

        String filePath = "./src/main/resources/bornholm.osm";

        OSMParser osm = new OSMParser();

        //ElementWrapper wrapper = osm.parse(filePath);

        IntHashMap<String> test = new IntHashMap<>(16);

        test.put(17263, "hello");


    }
}