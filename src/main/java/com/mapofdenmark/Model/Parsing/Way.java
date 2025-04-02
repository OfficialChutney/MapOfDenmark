package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.*;
import java.awt.geom.Point2D;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Way implements KDItem {
    protected Point2D.Float[] nodes;
    protected long id;
    protected String name;
    protected Bound bound;

    public Way(long id) {
        this.id = id;
        nodes = null;
        name = null;
        this.bound = new Bound();
    }


    public void setName(String name) {
        this.name = name;
    }

    public void addNodes(List<Point2D.Float> nodeList) {
        if(nodeList.isEmpty()) {
            return;
        }
        addNodes(nodeList.toArray(new Point2D.Float[nodeList.size()]));
    }

    public void addNodes(Point2D.Float[] nodeArray) {
        if(nodeArray == null) return;

        if(nodes == null) {
            nodes = nodeArray;
        }
    }

    public void setNodes(List<Point2D.Float> newNodes) {
        nodes = newNodes.toArray(new Point2D.Float[0]);
    }

    @Override
    public long getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public Point2D.Float[] getNodes() {
        return nodes;
    }

    @Override
    public String toString() {
        return "Way{" +
                "nodes=" + Arrays.toString(nodes) +
                ", id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public Point2D.Float getFirstNode() {
        if(nodes != null) {
            return nodes[0];
        }
        return null;
    }
    @Override
    public Point2D.Float getLastNode() {
        if(nodes != null) {
            return nodes[nodes.length - 1];
        }
        return null;
    }

    @Override
    public int numOfNodes() {
        if(nodes == null) {
            throw new RuntimeException("This way is null: " + id);
        }
        return nodes.length;
    }

    public void updateBound(Point2D.Float node) {
        if(node.x < bound.getMinLon()) {
            bound.setMinLon(node.x);
        }
        if(node.x > bound.getMaxLon()) {
            bound.setMaxLon(node.x);
        }
        if(node.y < bound.getMinLat()) {
            bound.setMinLat(node.y);
        }
        if(node.y > bound.getMaxLat()) {
            bound.setMaxLat(node.y);
        }
    }

    @Override
    public Bound getBound() {
        return bound;
    }

    @Override
    public KDItem restructureItem(Bound bound) {

        Way restructuredWay = new Way(id);
        restructuredWay.setName(name);

        List<Point2D.Float> restructuredNodes = new ArrayList<>();

        for (int i = 0; i < nodes.length - 1; i++) {
            boolean pointOneInside = false;
            boolean pointTwoInside = false;

            pointOneInside = DistanceUtil.pointInsideBox(nodes[i], bound);
            pointTwoInside = DistanceUtil.pointInsideBox(nodes[i + 1], bound);

            if(pointOneInside) {
                restructuredNodes.add(nodes[i]);
                restructuredWay.updateBound(nodes[i]);
            }
            if(pointTwoInside && i == (nodes.length - 1)) {
                restructuredNodes.add(nodes[i + 1]);
                restructuredWay.updateBound(nodes[i + 1]);
            }

            if((pointTwoInside && !pointOneInside) || (!pointTwoInside && pointOneInside)) {

                Point2D.Float intersectionNode = null;

                boolean west = DistanceUtil.doLinesIntersect(nodes[i], nodes[i + 1], bound.getLeftTop(), bound.getLeftBottom());
                boolean east = DistanceUtil.doLinesIntersect(nodes[i], nodes[i + 1], bound.getRightTop(), bound.getRightBottom());
                boolean north = DistanceUtil.doLinesIntersect(nodes[i], nodes[i + 1], bound.getRightTop(), bound.getLeftTop());
                boolean south = DistanceUtil.doLinesIntersect(nodes[i], nodes[i + 1], bound.getRightBottom(), bound.getLeftBottom());

                if(west && intersectionNode == null) {

                    intersectionNode = DistanceUtil.intersectionOfLineSegments(nodes[i], nodes[i + 1], bound.getLeftTop(), bound.getLeftBottom());
                }
                if(north && intersectionNode == null) {
                    DistanceUtil.intersectionOfLineSegments(nodes[i], nodes[i + 1], bound.getRightTop(), bound.getLeftTop());
                }
                if(south && intersectionNode == null) {
                    intersectionNode = DistanceUtil.intersectionOfLineSegments(nodes[i], nodes[i + 1], bound.getRightBottom(), bound.getLeftBottom());
                }
                if(east && intersectionNode == null) {
                    intersectionNode = DistanceUtil.intersectionOfLineSegments(nodes[i], nodes[i + 1], bound.getRightTop(), bound.getRightBottom());
                }

                if(intersectionNode != null) {
                    restructuredNodes.add(intersectionNode);
                }

            }

        }
        restructuredWay.addNodes(restructuredNodes);
        return restructuredWay;
    }

    @Override
    public String getType() {
        return "WAY";
    }



    public void draw(GraphicsContext gc, Bound bound, Color color, ElementTypes type) {
        double canvasWidth = gc.getCanvas().getWidth();
        double canvasHeight = gc.getCanvas().getHeight();

        // Calculate scale factors for both axes.
        double scaleX = canvasWidth / (bound.getMaxLon() - bound.getMinLon());
        double scaleY = canvasHeight / (bound.getMaxLat() - bound.getMinLat());

        // Choose the smaller scale to maintain the original aspect ratio.
        double scale = Math.min(scaleX, scaleY);

        // (Optional) Calculate offsets to center the drawing.
        double offsetX = (canvasWidth - (bound.getMaxLon() - bound.getMinLon()) * scale) / 2;
        double offsetY = (canvasHeight - (bound.getMaxLat() - bound.getMinLat()) * scale) / 2;

        gc.beginPath();

        // Compute the first node's coordinates with uniform scaling and offsets.
        float xOnMap = ((bound.getMaxLon() - nodes[0].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float)scale + (float)offsetX;
        float yOnMap = (nodes[0].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float)scale + (float)offsetY;

        if(getFirstNode() != getLastNode() ){
            gc.setStroke(color);
            gc.moveTo(xOnMap, yOnMap);
            // Draw the rest of the nodes.
            for (int i = 1; i < nodes.length; i++) {
                xOnMap = ((bound.getMaxLon() - nodes[i].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float)scale + (float)offsetX;
                yOnMap = (nodes[i].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float)scale + (float)offsetY;
                gc.lineTo(xOnMap, yOnMap);
            }
            gc.stroke();


            //fill
        } else if (type != ElementTypes.COASTLINE){
            gc.setFill(color);
            gc.moveTo(xOnMap, yOnMap);
            for (int i = 1; i < nodes.length; i++) {
                xOnMap = ((bound.getMaxLon() - nodes[i].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float)scale + (float)offsetX;
                yOnMap = (nodes[i].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float)scale + (float)offsetY;
                gc.lineTo(xOnMap, yOnMap);
            }

            gc.closePath();
            gc.fill();

        }

    }

}
