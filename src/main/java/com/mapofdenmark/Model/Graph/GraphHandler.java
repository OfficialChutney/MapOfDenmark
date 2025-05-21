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
 * Orchestrates the conversion of parsed OSM ways into a Graph suitable for pathfinding.
 * <p>
 * Maintains temporary mappings of node IDs to intersection indices and road tag metadata
 * while constructing directed Road segments, adding them to the graph, and building
 * a KD-tree index for nearest-road queries.
 * </p>
 */
public class GraphHandler {
    /**
     * Maps OSM node IDs to internal intersection vertex indices.
     */
    private Map<Long, Integer> intersections;
    /**
     * Stores tagging metadata for each way ID prior to graph construction.
     */
    private Map<Long, RoadTagInfo> roadInfo;

    private Map<Long, List<Restriction>> restrictionMap;
    private Map<Integer, List<Restriction>> vertexRestrictionMap;

    /**
     * Constructs a new GraphHandler with empty road metadata.
     */
    public GraphHandler() {
        roadInfo = new HashMap<>();
        restrictionMap = new HashMap<>();
        vertexRestrictionMap = new HashMap<>();
    }

    /**
     * Builds a directed graph of Road segments from the given list of ways.
     * <p>
     * Splits each way into segments at intersection nodes (linkCounter > 1),
     * creates forward/backward Road instances based on tag permissions,
     * assigns vertex IDs, and adds edges to the graph. Finally, constructs
     * a KD-tree over all segments for nearest-road lookup.
     * </p>
     *
     * @param highways list of parsed Way objects representing potential roads
     * @param lc       loading controller for progress updates
     * @return a Graph containing all directed Road edges and KD-tree index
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
     * Stores RoadTagInfo for a given way before graph construction.
     *
     * @param way                the Way to tag
     * @param maxSpeed           maximum allowed speed
     * @param isBikeable         true if bikes allowed
     * @param isDriveable        true if cars allowed
     * @param isWalkable         true if pedestrians allowed
     * @param forwardDirection   true if forward travel permitted
     * @param backwardsDirection true if backward travel permitted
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
     * Clears internal temporary mappings to free memory after graph construction.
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
