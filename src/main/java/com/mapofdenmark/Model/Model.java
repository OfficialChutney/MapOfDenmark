package com.mapofdenmark.Model;

import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.ElementWrapper;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;

import java.io.IOException;

public class Model {
    IntHashMap<Way> ways;
    IntHashMap<Node> nodes;

    public Model() throws Exception {
            String filePath = "./src/main/resources/bornholm.osm";
            OSMParser osm = new OSMParser();
            ElementWrapper wrapper = osm.parse(filePath);

            ways = wrapper.getWays();
            nodes = wrapper.getNodes();
    }

    public IntHashMap<Node> getNodes() {
        return nodes;
    }
    public IntHashMap<Way> getWays() {
        return ways;
    }

}
