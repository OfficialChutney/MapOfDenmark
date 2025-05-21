package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Place;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.GraphADT.RoadTagInfo;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Controller.UIControllers.LoadingController;
import com.mapofdenmark.Model.Parsing.Restriction;
import com.mapofdenmark.Model.Parsing.RestrictionType;

import javax.imageio.metadata.IIOMetadataFormatImpl;
import java.util.*;

/**
 * Turns the raw OSM roads into a graph you can run pathfinding on.
 * <p>
 * Keeps track of which map points become intersections and what each road allows,
 * builds one-way Road segments, and sets up a KD-tree for quick nearest-road lookups.
 * </p>
 */
public class GraphHandler {
    private Map<Long, Integer> intersections;
    private Map<Long, RoadTagInfo> roadInfo;
    private Map<Long, List<Restriction>> restrictionMap;
    private Map<Integer, List<Restriction>> vertexRestrictionMap;

    /**
     * Start with no roads or restrictions stored.
     */
    public GraphHandler() {
        roadInfo = new HashMap<>();
        restrictionMap = new HashMap<>();
        vertexRestrictionMap = new HashMap<>();
    }

    /**
     * Build a Graph from a bunch of Way objects.
     * <p>
     * It cuts each path at intersections, makes forward and backward Road pieces
     * based on the tagging rules, assigns numbers to the start/end points,
     * and feeds them into the graph. Then it builds a KD-tree for finding the closest road.
     * </p>
     *
     * @param highways list of Way objects to turn into graph edges
     * @param lc       UI helper to show progress (can be null)
     * @return a ready-to-use Graph with roads and KD-tree
     */
    public Graph constructGraph(List<Way> highways, LoadingController lc) {
        Graph graph = new Graph();
        intersections = new HashMap<>();
        List<Road> roads = new ArrayList<>();

        if (lc != null) {

            lc.updateInfoText("Creating Pathfinding graph...", true);

        }

        for (Way way : highways) {
            RoadTagInfo rti = roadInfo.get(way.getID());
            List<Node> nodes = way.getNodes();
            int startIdx = 0;

            while (startIdx < nodes.size() - 1) {
                Bound roadBound = new Bound();
                Node startNode = nodes.get(startIdx);

                if (startNode.getLinkCounter() <= 1 && startIdx != 0) {
                    startIdx++;
                    continue;
                }

                List<Node> segmentNodes = new ArrayList<>();
                segmentNodes.add(startNode);
                roadBound.updateBound(startNode);
                int endIdx = startIdx + 1;

                while (endIdx < nodes.size()) {
                    Node currentNode = nodes.get(endIdx);
                    roadBound.updateBound(currentNode);
                    segmentNodes.add(currentNode);

                    if (currentNode.getLinkCounter() > 1 || endIdx == nodes.size() - 1) {
                        break;
                    }
                    endIdx++;
                }

                Node firstNode = segmentNodes.getFirst();
                Node lastNode = segmentNodes.getLast();

                // Assign intersection IDs
                intersections.putIfAbsent(firstNode.getID(), intersections.size());
                intersections.putIfAbsent(lastNode.getID(), intersections.size());

                if (restrictionMap.containsKey(firstNode.getID()) && intersections.containsKey(firstNode.getID())) {
                    int vertex = intersections.get(firstNode.getID());
                    vertexRestrictionMap.put(vertex, restrictionMap.get(firstNode.getID()));
                }

                if (restrictionMap.containsKey(lastNode.getID()) && intersections.containsKey(lastNode.getID())) {
                    int vertex = intersections.get(lastNode.getID());
                    vertexRestrictionMap.put(vertex, restrictionMap.get(lastNode.getID()));
                }


                if (rti.isForward()) {
                    Road forwardRoad = new Road(way.getID(), rti, new ArrayList<>(segmentNodes), way.getNameBytes(), roadBound);
                    forwardRoad.setFrom(intersections.get(firstNode.getID()));
                    forwardRoad.setTo(intersections.get(lastNode.getID()));
                    graph.addEdge(forwardRoad);
                    roads.add(forwardRoad);
                }

                if (rti.isBackward()) {
                    List<Node> reversedNodes = new ArrayList<>(segmentNodes);
                    Collections.reverse(reversedNodes);
                    Road backwardRoad = new Road(way.getID(), rti, reversedNodes, way.getNameBytes(), roadBound);
                    backwardRoad.setFrom(intersections.get(lastNode.getID()));
                    backwardRoad.setTo(intersections.get(firstNode.getID()));
                    graph.addEdge(backwardRoad);
                    roads.add(backwardRoad);
                }

                startIdx = endIdx;
            }
            if (lc != null) {
                lc.updateGraphOffset(highways.size());
            }
        }

        graph.setRestrictionMap(vertexRestrictionMap);
        graph.setTree(roads);
        clean();
        graph.createComponents();
        return graph;
    }

    public static void processLandmarks(Graph graph, List<Place> landmarks) {

        if (landmarks.isEmpty()) return;

        float[][] landmarkToNodeCar = new float[landmarks.size()][];
        float[][] nodeToLandmarkCar = new float[landmarks.size()][];
        float[][] landmarkToNodeBike = new float[landmarks.size()][];
        float[][] nodeToLandmarkBike = new float[landmarks.size()][];

        Pathfinder pathfinder;
        float[][] distMarks;
        for (int i = 0; i < landmarks.size(); i++) {

            pathfinder = new Pathfinder(graph, TransportOption.CAR);
            distMarks = pathfinder.startLandmarkPathing(landmarks.get(i));
            landmarkToNodeCar[i] = distMarks[0];
            nodeToLandmarkCar[i] = distMarks[1];

            pathfinder = new Pathfinder(graph, TransportOption.BIKE);
            distMarks = pathfinder.startLandmarkPathing(landmarks.get(i));
            landmarkToNodeBike[i] = distMarks[0];
            nodeToLandmarkBike[i] = distMarks[1];
        }

        graph.setLandMarks(landmarkToNodeCar, nodeToLandmarkCar, landmarkToNodeBike, nodeToLandmarkBike, landmarks.size());


    }

    /**
     * Save the rules for a way before building the graph.
     * <p>
     * Records which modes (car, bike, walk) can use this way,
     * which directions, the speed limit, and if it's private.
     * </p>
     *
     * @param way                the map way to tag
     * @param maxSpeed           top speed on this road
     * @param isBikeable         can bikes go here?
     * @param isDriveable        can cars go here?
     * @param isWalkable         can people walk here?
     * @param forwardDirection   forward travel OK?
     * @param backwardsDirection backward travel OK?
     * @param privateRoad        is this a private road?
     */
    public void addToRoadMap(Way way, int maxSpeed, boolean isBikeable, boolean isDriveable, boolean isWalkable, boolean forwardDirection, boolean backwardsDirection, boolean privateRoad) {
        RoadTagInfo rti = new RoadTagInfo(isDriveable, isBikeable, isWalkable, forwardDirection, backwardsDirection, maxSpeed, privateRoad);
        roadInfo.put(way.getID(), rti);
    }

    public void addRestriction(long from, long via, long to, RestrictionType type) {
        restrictionMap.computeIfAbsent(via, k -> new ArrayList<>())
                .add(new Restriction(from, to, type));
    }


    public void addRestriction(long from, long via, long to, RestrictionType type, Set<TransportOption> exception) {
        restrictionMap.computeIfAbsent(via, k -> new ArrayList<>())
                .add(new Restriction(from, to, type, exception));
    }


    /**
     * Clear out temp data once the graph is done to free memory.
     */
    public void clean() {
        roadInfo.clear();
        roadInfo = null;
        intersections.clear();
        intersections = null;
        restrictionMap.clear();
        restrictionMap = null;
    }
}
