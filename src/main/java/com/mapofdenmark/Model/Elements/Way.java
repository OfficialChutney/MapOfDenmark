package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.ADT.IntHashMap;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Way extends Element {
    private final long[] nodes;
    private final boolean highway;

    public Way(long id, HashMap<String, String> tags, long[] nodes, boolean highway) {
        super(id, tags);
        this.nodes = nodes;
        this.highway = highway;
    }

    public long[] getNodes() {
        return nodes;
    }

    public boolean isHighway() {
        return highway;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("WAY").append("\n");
        builder.append(super.toString());

        if(nodes.length != 0) {
            builder.append("**NODES IN WAY**").append("\n");;
            for (long id : nodes) {
                builder.append("Node ID: ").append(id).append("\n");

            }
        }

        return builder.toString();
    }
}
