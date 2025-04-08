package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

public class ParserUtil {

    public static List<Way> fixBoundaries(List<Way> boundaries) {
        List<Way> newBoundaries = new ArrayList<>(boundaries.size());
        for (Way way : boundaries) {
            if (way instanceof Relation r) {
                newBoundaries.addAll(fixUnconnectedBoundaries(r));
            } else {
                newBoundaries.add(way);
            }
        }

        return newBoundaries;

    }

    public static List<Way> fixUnconnectedBoundaries(Relation relation) {

        System.out.println("Trying to fix: " + relation.name);

        List<Way> connected = new ArrayList<>();

        Set<Way> checked = new HashSet<>(); //Set to keep track og ways already fixed.

        List<Way> boundaryWays = relation.getOuter(); //Get the ways from the boundary relation

        FrontSortComparator fsc = new FrontSortComparator();

        boundaryWays.sort(fsc);

        while (!boundaryWays.isEmpty()) {
            Way prevWay = boundaryWays.getFirst(); // Get the first way. The starting way.
            boundaryWays.removeFirst(); //Remove it from the list so we dont add it to the KDTree. Same reason why we dont need to add it to the set of checked ways.
            KDTree<Way> boundaryTree = new KDNode<>(boundaryWays); //New KD Tree of the ways of the relation.
            ArrayList<Point2D.Float> nodes = new ArrayList<>(Arrays.asList(prevWay.getNodes())); // Add all nodes from the starting way

            boolean checkLastNode = true; //Wether or not the match of the node was found on the first or last node.
            while (nodes.getFirst() != nodes.getLast()) {
                Point2D.Float nodeToCheck = (checkLastNode) ? prevWay.getLastNode() : prevWay.getFirstNode();
                Way checkingWay = boundaryTree.nearestNonDuplicate(nodeToCheck, checked);

                if (nodeToCheck == checkingWay.getFirstNode()) {
                    for (int i = 1; i < checkingWay.nodes.length; i++) {
                        nodes.add(checkingWay.getNodes()[i]);
                    }
                    checkLastNode = true;
                } else if (nodeToCheck == checkingWay.getLastNode()) {
                    for (int i = checkingWay.nodes.length - 1; i >= 0; i--) {
                        nodes.add(checkingWay.getNodes()[i]);
                    }
                    checkLastNode = false;
                } else {
                    throw new RuntimeException("Couldnt find node matching" + nodeToCheck.toString());
                }

                int index = Collections.binarySearch(boundaryWays, checkingWay, fsc);
                if(index >= 0) {
                    boundaryWays.remove(checkingWay);
                }

                checked.add(checkingWay);
                prevWay = checkingWay;
            }

            Way way = new Way(relation.getID());
            way.addNodes(nodes);
            way.updateBound();
            connected.add(way);
        }

        return connected;

    }


}
