package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

public class ParserUtil {

    public static List<Way> fixBoundaries(List<Way> boundaries, Relation relation) {


        if(boundaries.getFirst().getFirstNode() == boundaries.getLast().getLastNode()) {
            return boundaries;
        }

        List<Way> newBoundaries = new ArrayList<>(boundaries.size());
        List<Way> unconnected = new ArrayList<>();

        for (Way way : boundaries) {
            if(way.getFirstNode() == way.getLastNode()) {
                newBoundaries.add(way);
            } else {
                unconnected.add(way);
            }
        }

        newBoundaries.addAll(fixUnconnectedBoundaries(unconnected, relation));

        return newBoundaries;

    }

    public static List<Way> fixUnconnectedBoundaries(List<Way> ways, Relation relation) {

        //System.out.println("Trying to fix: " + name);

        List<Way> connected = new ArrayList<>();

        //Get the ways from the boundary relation

        FrontSortComparator fsc = new FrontSortComparator();

        ways.sort(fsc);
        int added = 0;
        Set<Way> checked = new HashSet<>(); //Set to keep track og ways already fixed.
        while (checked.size() < ways.size()) {
            Way prevWay = ways.getFirst(); // Get the first way. The starting way.
            ways.removeFirst(); //Remove it from the list so we dont add it to the KDTree. Same reason why we dont need to add it to the set of checked ways.
            KDTree<Way> boundaryTree = new KDNode<>(ways); //New KD Tree of the ways of the relation.
            ArrayList<Point2D.Float> nodes = new ArrayList<>(Arrays.asList(prevWay.getNodes())); // Add all nodes from the starting way

            boolean checkLastNode = true; //Wether or not the match of the node was found on the first or last node.
            while (nodes.getFirst() != nodes.getLast()) {
                Point2D.Float nodeToCheck = (checkLastNode) ? prevWay.getLastNode() : prevWay.getFirstNode();
                Way checkingWay = boundaryTree.nearestNonDuplicate(nodeToCheck, checked);

                if(checkingWay == null) {
                    break;
                }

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
                    throw new RuntimeException("Couldnt find node matching" + nodeToCheck.toString() + " for relation: " + relation.name + " with ID: " + relation.getID());
                }

                checked.add(checkingWay);
                prevWay = checkingWay;
            }


            boundaryTree.purge();
            boundaryTree = null;


            Way way = new Way(prevWay.getID());
            way.addNodes(nodes);
            way.updateBound();
            connected.add(way);
            System.gc();
        }

        return connected;

    }


}
