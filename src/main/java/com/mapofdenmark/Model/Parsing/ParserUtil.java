package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

public class ParserUtil {

    public static List<Way> fixBoundaries(List<Way> boundaries, Relation relation) {


        if (boundaries.getFirst().getFirstNode() == boundaries.getLast().getLastNode()) {
            return boundaries;
        }

        List<Way> newBoundaries = new ArrayList<>(boundaries.size());
        List<Way> unconnected = new ArrayList<>();

        for (Way way : boundaries) {
            if (way.getFirstNode() == way.getLastNode()) {
                newBoundaries.add(way);
            } else {
                unconnected.add(way);
            }
        }

        newBoundaries.addAll(fixUnconnectedBoundaries(unconnected, relation));

        return newBoundaries;

    }

    public static List<Way> fixUnconnectedBoundaries(List<Way> ways, Relation relation) {

        List<Way> mergedWayList = new ArrayList<>();

        Map<Point2D.Float, Way> pieces = new HashMap<>();

        for (Way way : ways) {

            Way hasFirst = pieces.remove(way.getFirstNode());
            Way hasLast = pieces.remove(way.getLastNode());

            Way merged = null;

            if (hasFirst != null) {
                if (way.getFirstNode().equals(hasFirst.getLastNode())) {
                    merged = merge(hasFirst, way, false);


                } else if (way.getFirstNode().equals(hasFirst.getFirstNode())) {
                    merged = merge(hasFirst, way, true);
                }
            } else if (hasLast != null) {
                if (way.getLastNode().equals(hasLast.getFirstNode())) {

                    merged = merge(way, hasLast, false);


                } else if (way.getLastNode().equals(hasLast.getLastNode())) {
                    merged = merge(hasLast, way, true);
                }
            }
            if (merged != null) {
                pieces.put(merged.getFirstNode(), merged);
                pieces.put(merged.getLastNode(), merged);

            } else {
                pieces.put(way.getFirstNode(), way);
                pieces.put(way.getLastNode(), way);
            }
        }

        pieces.forEach((node, way) -> {
            if (way.getLastNode().equals(node)) {
                mergedWayList.add(way);
            }
        });
        return mergedWayList;
    }


    public static Way merge(Way first, Way second, boolean reverseSecond) {

        if (first == null && second == null) {
            throw new RuntimeException("Both is null!");
        } else if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }

        int lengthOfCoords = second.numOfNodes() + first.numOfNodes() - 1;
        Way mergedWay = new Way(first.getID());
        Point2D.Float[] nodes = new Point2D.Float[lengthOfCoords];

        if (reverseSecond) {
            second.reverse();
        }

        for (int i = 0; i < first.numOfNodes(); i++) {
            nodes[i] = first.getNodes()[i];
        }
        for (int i = 1; i < second.numOfNodes(); i++) {
            int position = i - 1 + first.numOfNodes();
            nodes[position] = second.getNodes()[i];
        }

        mergedWay.addNodes(nodes);

        return mergedWay;

    }


}