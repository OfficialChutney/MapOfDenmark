package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.util.*;

public class ParserUtil {
    private static final float TOLERANCE = 1e-6f; // Tolerance for point comparison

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

    public static List<Way> reconnectBrokenWays(List<Way> inputWays) {
        Map<Point2D.Float, Way> nodeToWayMap = new HashMap<>();

        for (Way current : inputWays) {
            Point2D.Float start = current.getFirstNode();
            Point2D.Float end = current.getLastNode();

            Way attachAtStart = nodeToWayMap.remove(start);
            Way attachAtEnd = nodeToWayMap.remove(end);

            Way combined = null;

            if (attachAtStart != null) {
                if (start == attachAtStart.getLastNode()) {
                    combined = mergeWays(attachAtStart, current, false);
                } else if (start == attachAtStart.getFirstNode()) {
                    combined = mergeWays(attachAtStart, current, true);
                }
            } else if (attachAtEnd != null) {
                if (end == attachAtEnd.getFirstNode()) {
                    combined = mergeWays(current, attachAtEnd, false);
                } else if (end == attachAtEnd.getLastNode()) {
                    combined = mergeWays(attachAtEnd, current, true);
                }
            }

            Way toStore = (combined != null) ? combined : current;

            nodeToWayMap.put(toStore.getFirstNode(), toStore);
            nodeToWayMap.put(toStore.getLastNode(), toStore);
        }

        // Filter out duplicate ways by checking one side of the map entries
        ArrayList<Way> connected = new ArrayList<>();
        for (Map.Entry<Point2D.Float, Way> entry : nodeToWayMap.entrySet()) {
            Way way = entry.getValue();
            if (entry.getKey() == way.getLastNode()) {
                connected.add(way);
            }
        }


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

    public static List<Way> compareFix(List<Way> ways, Relation relation) {
        List<Way> connected = new ArrayList<>();
        HashMap<Point2D.Float, Way> wayHashMap = new HashMap<>();

        for (Way way : ways) {
            if (pointsEqual(way.getFirstNode(), way.getLastNode())) {
                connected.add(way);
                continue;
            }

            Way front = wayHashMap.remove(way.getFirstNode());
            Way back = wayHashMap.remove(way.getLastNode());

            boolean reverseFirst = false;
            boolean reverseSecond = false;

            if (front != null) {
                reverseFirst = pointsEqual(front.getFirstNode(), way.getFirstNode());
            }
            if (back != null) {
                reverseSecond = pointsEqual(back.getLastNode(), way.getLastNode());
            }

            Way newWay = merge(merge(front, way, reverseFirst), back, reverseSecond);
            logDebug("Merged Way: " + newWay);

            wayHashMap.put(newWay.getLastNode(), newWay);
        }

        connected.addAll(wayHashMap.values());

        // Verify that all ways are closed
        for (Way way : connected) {
            if (!pointsEqual(way.getFirstNode(), way.getLastNode())) {
                String message = String.format(
                        "Error in Relation ID: %d%n" +
                                "Could not connect relation. First point does not match last point.%n" +
                                "First Point: %s ID: %d%n" +
                                "Last Point: %s ID: %d",
                        relation.getID(),
                        way.getFirstNode(), ((Node) way.getFirstNode()).getId(),
                        way.getLastNode(), ((Node) way.getLastNode()).getId()
                );
                throw new RuntimeException(message);
            }
        }

        return connected;
    }

    public static Way merge(Way first, Way second, boolean secondReverse) {
        if (first == null && second == null) {
            throw new RuntimeException("Can't merge 2 null ways");
        }

        if (first == null) {
            return second;
        }

        if (second == null) {
            return first;
        }

        int totalNodes = first.numOfNodes() + second.numOfNodes() - 1;
        Point2D.Float[] nodes = new Point2D.Float[totalNodes];

        // Copy nodes from the first way
        Point2D.Float[] firstNodes = first.getNodes();
        System.arraycopy(firstNodes, 0, nodes, 0, firstNodes.length);

        // Copy nodes from the second way, skipping the first node to avoid duplication
        Point2D.Float[] secondNodes = second.getNodes();
        int offset = firstNodes.length;

        if (secondReverse) {
            for (int i = secondNodes.length - 2; i >= 0; i--) {
                nodes[offset++] = secondNodes[i];
            }
        } else {
            for (int i = 1; i < secondNodes.length; i++) {
                nodes[offset++] = secondNodes[i];
            }
        }

        Way newWay = new Way(first.getID());
        newWay.addNodes(nodes);
        return newWay;
    }

    public static boolean pointsEqual(Point2D.Float a, Point2D.Float b) {
        return a == b;


        //return Math.abs(a.x - b.x) < TOLERANCE && Math.abs(a.y - b.y) < TOLERANCE;
    }

    private static void logDebug(String message) {
        System.out.println("[DEBUG] " + message);
    }


}