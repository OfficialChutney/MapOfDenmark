package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

public class ParserUtil {

    public static List<Way> fixBoundaries(List<Way> boundaries, boolean isBoundary) {

        List<Way> newBoundaries = new ArrayList<>(boundaries.size());
        List<Way> unconnected = new ArrayList<>();

        for (Way way : boundaries) {
            if (way.getFirstNode() == way.getLastNode()) {
                newBoundaries.add(way);
            } else {
                unconnected.add(way);
            }
        }

        try {
            newBoundaries.addAll(fixUnconnectedBoundaries(unconnected));
        } catch(Exception e) {
            newBoundaries.addAll(reconnectBrokenWays(unconnected));
        }

        return newBoundaries;
    }

    public static List<Way> reconnectBrokenWays(List<Way> inputWays) {
        List<Way> connectedWays = new ArrayList<>();
        Map<Point2D.Float, Way> nodeToWayMap = new HashMap<>();

        for (Way current : inputWays) {
            Point2D.Float start = current.getFirstNode();
            Point2D.Float end = current.getLastNode();

            Way attachAtStart = nodeToWayMap.remove(start);
            Way attachAtEnd = nodeToWayMap.remove(end);

            Way combined = null;

            if (attachAtStart != null) {
                if (start.equals(attachAtStart.getLastNode())) {
                    combined = mergeWays(attachAtStart, current, false);
                } else if (start.equals(attachAtStart.getFirstNode())) {
                    combined = mergeWays(attachAtStart, current, true);
                }
            } else if (attachAtEnd != null) {
                if (end.equals(attachAtEnd.getFirstNode())) {
                    combined = mergeWays(current, attachAtEnd, false);
                } else if (end.equals(attachAtEnd.getLastNode())) {
                    combined = mergeWays(attachAtEnd, current, true);
                }
            }

            Way toStore = (combined != null) ? combined : current;

            nodeToWayMap.put(toStore.getFirstNode(), toStore);
            nodeToWayMap.put(toStore.getLastNode(), toStore);
        }

        // Filter out duplicate ways by checking one side of the map entries
        Set<Way> uniqueWays = new HashSet<>();
        for (Map.Entry<Point2D.Float, Way> entry : nodeToWayMap.entrySet()) {
            Way way = entry.getValue();
            if (entry.getKey().equals(way.getLastNode())) {
                uniqueWays.add(way);
            }
        }

        connectedWays.addAll(uniqueWays);
        return connectedWays;
    }


    public static List<Way> fixUnconnectedBoundaries(List<Way> ways) {

        List<Way> connected = new ArrayList<>();

        List<Way> boundaries = new ArrayList<>(ways);

        Set<Way> checked = new HashSet<>(); //Set to keep track og ways already fixed.

        //Get the ways from the boundary relation

        FrontSortComparator fsc = new FrontSortComparator();

        boundaries.sort(fsc);

        while (!boundaries.isEmpty()) {
            Way prevWay = boundaries.getFirst(); // Get the first way. The starting way.
            boundaries.removeFirst(); //Remove it from the list so we dont add it to the KDTree. Same reason why we dont need to add it to the set of checked ways.
            KDTree<Way> boundaryTree = new KDNode<>(boundaries); //New KD Tree of the ways of the relation.
            ArrayList<Point2D.Float> nodes = new ArrayList<>(Arrays.asList(prevWay.getNodes())); // Add all nodes from the starting way

            try {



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

                int index = Collections.binarySearch(boundaries, checkingWay, fsc);
                if (index >= 0) {
                    boundaries.remove(checkingWay);
                }

                checked.add(checkingWay);
                prevWay = checkingWay;
            }

            } catch(Exception e) {
                boundaries.clear();
                boundaryTree.purge();
                throw new RuntimeException("Didn't work. Cleared first");
            }

            Way way = new Way(prevWay.getID());
            way.addNodes(nodes);
            way.updateBound();
            connected.add(way);
            boundaryTree.purge();
        }
        ways.clear();
        ways = null;
        return connected;
    }


    public static Way mergeWays(Way primary, Way secondary, boolean shouldReverseSecondary) {
        if (primary == null && secondary == null) {
            throw new IllegalArgumentException("Cannot merge null Ways.");
        } else if (primary == null) {
            return secondary;
        } else if (secondary == null) {
            return primary;
        }

        if (shouldReverseSecondary) {
            secondary.reverse();
        }

        int combinedSize = primary.numOfNodes() + secondary.numOfNodes() - 1;
        List<Point2D.Float> combinedNodes = new ArrayList<>(combinedSize);

        // Add all nodes from the primary way
        Collections.addAll(combinedNodes, primary.getNodes());

        // Add all nodes from the secondary way except the first to avoid duplication
        Point2D.Float[] secondaryNodes = secondary.getNodes();
        for (int i = 1; i < secondaryNodes.length; i++) {
            combinedNodes.add(secondaryNodes[i]);
        }

        Way result = new Way(primary.getID());
        result.addNodes(combinedNodes.toArray(new Point2D.Float[0]));
        return result;
    }



}