package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Relation;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

/**
 * Helpers for fixing up boundary ways (like coastlines or area outlines) so they join end-to-end.
 */
public class ParserUtil {

    /**
     * Split closed loops from loose ends, then try to link the loose segments into loops.
     *
     * @param boundaries list of boundary ways to process
     * @param relation   parent relation (used for error context)
     * @return all boundaries now in proper closed loops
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
     * Build closed loops out of ways that do not yet connect at both ends.
     *
     * @param ways     segments that need joining
     * @param relation parent relation (for logging failures)
     * @return         newly formed loops as Way objects
     * @throws RuntimeException if a segment cannot be linked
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
     * Fallback linear search when KD-tree lookup fails.
     *
     * @param boundaries ways to try
     * @param nodes      nodes collected so far
     * @return the matching way or null if none joins correctly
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
     * If a way starts or ends at the chain's last node, append its nodes to extend the chain.
     *
     * @param way   candidate segment
     * @param nodes current node sequence
     * @return the way if it was appended, otherwise null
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
     * Check if two node references point to the same object.
     *
     * @param a first point
     * @param b second point
     * @return true if they are identical references
     */
    public static boolean pointsEqual(Point2D.Float a, Point2D.Float b) {
        return a == b;
    }


}