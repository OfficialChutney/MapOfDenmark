package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.GraphADT.RoadTagInfo;
import com.mapofdenmark.Model.Parsing.Node;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.View.Controllers.LoadingController;

import java.util.*;

public class GraphHandler {
    private Map<Long, Integer> intersections;
    private Map<Long, RoadTagInfo> roadInfo;

    public GraphHandler() {
        roadInfo = new HashMap<>();
    }

    public Graph constructGraph(List<Way> highways, LoadingController lc) {
        Graph graph = new Graph();
        intersections = new HashMap<>();
        List<Road> roads = new ArrayList<>();
        lc.updateInfoText("Creating Pathfinding graph...", true);

        for (Way way : highways) {
            RoadTagInfo rti = roadInfo.get(way.getID());
            List<Node> nodes = way.getNodes();
            int startIdx = 0;

            while (startIdx < nodes.size() - 1) {
                Node startNode = nodes.get(startIdx);

                if (startNode.getLinkCounter() <= 1 && startIdx != 0) {
                    startIdx++;
                    continue;
                }

                List<Node> segmentNodes = new ArrayList<>();
                segmentNodes.add(startNode);
                int endIdx = startIdx + 1;

                while (endIdx < nodes.size()) {
                    Node currentNode = nodes.get(endIdx);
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

                if (rti.isForward()) {
                    Road forwardRoad = new Road(way.getID(), rti, new ArrayList<>(segmentNodes), way.getNameBytes());
                    forwardRoad.setFrom(intersections.get(firstNode.getID()));
                    forwardRoad.setTo(intersections.get(lastNode.getID()));
                    graph.addEdge(forwardRoad);
                    roads.add(forwardRoad);
                }

                if (rti.isBackward()) {
                    List<Node> reversedNodes = new ArrayList<>(segmentNodes);
                    Collections.reverse(reversedNodes);
                    Road backwardRoad = new Road(way.getID(), rti, reversedNodes, way.getNameBytes());
                    backwardRoad.setFrom(intersections.get(lastNode.getID()));
                    backwardRoad.setTo(intersections.get(firstNode.getID()));
                    graph.addEdge(backwardRoad);
                    roads.add(backwardRoad);
                }

                startIdx = endIdx;
            }
            lc.updateGraphOffset(highways.size());
        }

        graph.setTree(roads);
        clean();
        return graph;
    }

    public void addToRoadMap(Way way, int maxSpeed, boolean isBikeable, boolean isDriveable, boolean isWalkable, boolean forwardDirection, boolean backwardsDirection) {
        RoadTagInfo rti = new RoadTagInfo(isBikeable, isDriveable, isWalkable, forwardDirection, backwardsDirection, maxSpeed);
        roadInfo.put(way.getID(), rti);
    }

    public void clean() {
        roadInfo.clear();
        roadInfo = null;
        intersections.clear();
        intersections = null;
    }
}
