package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

public class ParserUtil {

    public static List<Way> fixBoundaries(List<Way> boundaries, Relation relation) {
        ArrayList<Way> connected = new ArrayList<>();
        ArrayList<Way> unconnected = new ArrayList<>();

        for (Way way : boundaries) {
            if(pointsEqual(way.getFirstNode(), way.getLastNode())) {
                connected.add(way);
            } else {
                unconnected.add(way);
            }
        }


        connected.addAll(fixUnconnectedBoundaries(unconnected, relation));
        return connected;
    }


    public static List<Way> fixUnconnectedBoundaries(List<Way> ways, Relation relation) {

        List<Way> connected = new ArrayList<>();

        List<Way> boundaries = new ArrayList<>(ways);

        Set<Way> checked = new HashSet<>(); //Set to keep track og ways already fixed.
        StringBuilder logList = new StringBuilder();

        //Get the ways from the boundary relation

        FrontSortComparator fsc = new FrontSortComparator();

        boundaries.sort(fsc);

        while (!boundaries.isEmpty()) {
            Way checkingWay = boundaries.removeFirst();
            Way prevWay = checkingWay;
            logList.append(checkingWay.getID()).append("\n"); // Get the first way. The starting way.
            KDTree<Way> boundaryTree = new KDNode<>(boundaries); //New KD Tree of the ways of the relation.
            ArrayList<Point2D.Float> nodes = new ArrayList<>(Arrays.asList(checkingWay.getNodes())); // Add all nodes from the starting way
            while (nodes.getFirst() != nodes.getLast()) {
                checkingWay = boundaryTree.nearestNonDuplicate(nodes.getLast(), checked);

                if (checkingWay == null) {
                    checkingWay = manualCoastline(boundaries, nodes);
                } else {
                    checkingWay = addNodesToWay(checkingWay, nodes);

                    if (checkingWay == null) {
                        checkingWay = manualCoastline(boundaries, nodes);
                    }

                }

                if (checkingWay == null) {
                    String build = "Couldnt find node matching" + nodes.getLast().toString() + "\n" +
                            "Name: " + relation.name + " ID: " + relation.getID() + "\n" +
                            "Previous appended Way ID: " + prevWay.getID() + "\n" +
                            "Log list in order: " + "\n" +
                            logList;
                    throw new RuntimeException(build);

                }

                int index = Collections.binarySearch(boundaries, checkingWay, fsc);
                if (index >= 0) {
                    boundaries.remove(checkingWay);
                }

                checked.add(checkingWay);
                logList.append(checkingWay.getID()).append("\n");
                prevWay = checkingWay;
            }


            Way way = new Way(checkingWay.getID());
            way.addNodes(nodes);
            way.updateBound();
            connected.add(way);
            boundaryTree.purge();
        }
        ways.clear();
        return connected;
    }

    public static Way manualCoastline(List<Way> boundaries, ArrayList<Point2D.Float> nodes) {
        System.out.println("Manual called");
        for (Way way : boundaries) {
            Way checkingWay = addNodesToWay(way, nodes);
            if (checkingWay != null) {
                return checkingWay;
            }
        }
        return null;
    }

    public static Way addNodesToWay(Way way, ArrayList<Point2D.Float> nodes) {
        if (pointsEqual(way.getFirstNode(), nodes.getLast())) {
            for (int i = 1; i < way.nodes.length; i++) {
                nodes.add(way.getNodes()[i]);
            }
            return way;
        } else if (pointsEqual(way.getLastNode(), nodes.getLast())) {
            for (int i = way.nodes.length - 2; i >= 0; i--) {
                nodes.add(way.getNodes()[i]);
            }
            return way;
        }
        return null;
    }

    public static boolean pointsEqual(Point2D.Float a, Point2D.Float b) {
        return a == b;
    }


}