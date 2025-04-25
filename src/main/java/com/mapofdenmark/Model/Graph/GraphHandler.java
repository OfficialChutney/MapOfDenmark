package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.GraphADT.RoadTagInfo;
import com.mapofdenmark.Model.Parsing.Node;
import com.mapofdenmark.Model.Parsing.Way;

import java.util.*;

public class GraphHandler {
    private Map<Long, Integer> intersections;
    private Map<Long, RoadTagInfo> roadInfo;
    private int numOfVertices;


    public GraphHandler() {
        roadInfo = new HashMap<>();
    }

    public Graph constructGraph(List<Way> highways) {
        Graph graph = new Graph(numOfVertices);
        intersections = new HashMap<>(numOfVertices);
        List<Road> roads = new ArrayList<>();


        for (Way way : highways) {
            RoadTagInfo rti = roadInfo.get(way.getID());
            for (int i = 0; i < way.getNodes().size() - 1; i++) {
                Node firstNode = way.getNodes().get(i);
                Node lastNode = way.getNodes().get(i + 1);

                if (!intersections.containsKey(firstNode.getID())) {
                    intersections.put(firstNode.getID(), intersections.size());
                }
                if (!intersections.containsKey(lastNode.getID())) {
                    intersections.put(lastNode.getID(), intersections.size());
                }

                if (rti.isForward()) {
                    Road forwardRoad = new Road(way.getID(), rti, new ArrayList<>(List.of(firstNode, lastNode)));
                    forwardRoad.setFrom(intersections.get(firstNode.getID()));
                    forwardRoad.setTo(intersections.get(lastNode.getID()));
                    graph.addEdge(forwardRoad);
                    roads.add(forwardRoad);
                }

                if (rti.isBackward()) {
                    Road backwardRoad = new Road(way.getID(), rti, new ArrayList<>(List.of(lastNode, firstNode)));
                    backwardRoad.setFrom(intersections.get(lastNode.getID()));
                    backwardRoad.setTo(intersections.get(firstNode.getID()));
                    graph.addEdge(backwardRoad);
                    roads.add(backwardRoad);
                }
            }
        }

        graph.setTree(roads);
        return graph;
    }

    public void addIntersections(int vertices) {
        numOfVertices += vertices;
    }

    public void addToRoadMap(Way way, int maxSpeed, boolean isBikeable, boolean isDriveable, boolean isWalkable, boolean forwardDirection, boolean backwardsDirection) {
        RoadTagInfo rti = new RoadTagInfo(isBikeable, isDriveable, isWalkable, forwardDirection, backwardsDirection, maxSpeed);
        roadInfo.put(way.getID(), rti);
    }
}
