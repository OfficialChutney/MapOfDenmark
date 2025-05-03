package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Relation;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

/**
 * Utility class providing methods for repairing and connecting boundary ways
 * (e.g., coastlines, area boundaries) based on their start and end nodes.
 */
public class ParserUtil {

    /**
     * Separates closed (connected) ways from unconnected ones and attempts
     * to fix the latter by connecting sequences of boundary segments.
     *
     * @param boundaries list of boundary {@link Way} objects to process
     * @param relation   the parent {@link Relation} containing these ways
     * @return a list of fully connected boundary ways
     */
    public static List<Way> fixBoundaries(List<Way> boundaries, Relation relation) {
        ArrayList<Way> connected = new ArrayList<>();
        ArrayList<Way> unconnected = new ArrayList<>();

        for (Way way : boundaries) {
            if(pointsEqual(way.getNodes().getFirst(), way.getNodes().getLast())) {
                connected.add(way);
            } else {
                unconnected.add(way);
            }
        }


        connected.addAll(fixUnconnectedBoundaries(unconnected, relation));
        return connected;
    }

    /**
     * Attempts to join sequences of unconnected boundary ways into closed loops
     * by iteratively finding the next nearest segment that matches the last node.
     *
     * @param ways     list of unconnected boundary {@link Way} objects
     * @param relation the parent {@link Relation} for logging context
     * @return list of newly connected boundary ways
     * @throws RuntimeException if a matching way cannot be found for a segment
     */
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
            ArrayList<Node> nodes = new ArrayList<>(checkingWay.getNodes()); // Add all nodes from the starting way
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
                            "Name: " + relation.getName() + " ID: " + relation.getID() + "\n" +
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

    /**
     * Fallback method that linearly scans ways to find a segment matching the
     * current end node when KD-tree search fails.
     *
     * @param boundaries list of candidate {@link Way} segments
     * @param nodes      current list of nodes collected so far
     * @return the matching {@link Way} or null if none found
     */
    public static Way manualCoastline(List<Way> boundaries, List<Node> nodes) {
        System.out.println("Manual called");
        for (Way way : boundaries) {
            Way checkingWay = addNodesToWay(way, nodes);
            if (checkingWay != null) {
                return checkingWay;
            }
        }
        return null;
    }

    /**
     * Attempts to append or prepend nodes from a way to the current node list
     * if its first or last node matches the last collected node.
     *
     * @param way   the candidate {@link Way} segment
     * @param nodes the current list of {@link Node} objects forming the boundary
     * @return the way if nodes were appended, otherwise null
     */
    public static Way addNodesToWay(Way way, List<Node> nodes) {
        if (pointsEqual(way.getFirstNode(), nodes.getLast())) {
            for (int i = 1; i < way.numOfNodes(); i++) {
                nodes.add(way.getNodes().get(i));
            }
            return way;
        } else if (pointsEqual(way.getLastNode(), nodes.getLast())) {
            for (int i = way.numOfNodes() - 2; i >= 0; i--) {
                nodes.add(way.getNodes().get(i));
            }
            return way;
        }
        return null;
    }

    /**
     * Determines if two points reference the same object (identity equality).
     *
     * @param a first point
     * @param b second point
     * @return true if both references are the same, false otherwise
     */
    public static boolean pointsEqual(Point2D.Float a, Point2D.Float b) {
        return a == b;
    }


}