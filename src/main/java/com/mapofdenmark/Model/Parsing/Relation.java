package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;

import java.awt.geom.Point2D;
import java.util.*;

public class Relation extends Way implements KDItem {
    private ArrayList<Way> inner;
    public ArrayList<Way> outer;

    public Relation(long id) {
        super(id);
        inner = new ArrayList<>();
        outer = new ArrayList<>();
    }

    public void addMember(Way way, String role) {
        if (role.equals("outer")) {
            outer.add(way);
        } else {
            inner.add(way);
        }
    }

    @Override
    public String toString() {
        return "Relation{" +
                "nodes=" + Arrays.toString(getNodes()) +
                ", id=" + getID() +
                ", name='" + getName() + '\'' +
                "inner=" + inner +
                ", outer=" + outer +
                '}';
    }

    @Override
    public Point2D.Float[] getNodes() {
        Point2D.Float[] nodes = new Point2D.Float[numOfNodes()];
        int i = 0;
        for (Way way : inner) {
            Point2D.Float[] innerNodes = way.getNodes();
            for (Point2D.Float innerNode : innerNodes) {
                nodes[i] = innerNode;
                i++;
            }
        }
        for (Way way : outer) {
            Point2D.Float[] outerNodes = way.getNodes();
            for (Point2D.Float innerNode : outerNodes) {
                nodes[i] = innerNode;
                i++;
            }
        }

        return nodes;

    }

    @Override
    public int numOfNodes() {
        int numOfNodes = 0;
        if (inner != null) {
            for (Way way : inner) {
                numOfNodes += way.numOfNodes();
            }
        }

        if (outer != null) {
            for (Way way : outer) {
                numOfNodes += way.numOfNodes();
            }
        }

        return numOfNodes;

    }

    @Override
    public Point2D.Float getFirstNode() {
        if (super.getFirstNode() != null) {
            return super.getFirstNode();
        } else if (!outer.isEmpty()) {
            return outer.getFirst().getFirstNode();
        } else if (!inner.isEmpty()) {
            return inner.getFirst().getFirstNode();
        }
        return null;
    }

    @Override
    public Point2D.Float getLastNode() {
        if (super.getLastNode() != null) {
            return super.getLastNode();
        } else if (!outer.isEmpty()) {
            return outer.getLast().getLastNode();
        } else if (!inner.isEmpty()) {
            return inner.getLast().getLastNode();
        }
        return null;
    }

    public void updateBound(Way way) {
        if (way.getBound().getMinLon() < bound.getMinLon()) {
            bound.setMinLon(way.getBound().getMinLon());
        }
        if (way.getBound().getMaxLon() > bound.getMaxLon()) {
            bound.setMaxLon(way.getBound().getMaxLon());
        }
        if (way.getBound().getMinLat() < bound.getMinLat()) {
            bound.setMinLat(way.getBound().getMinLat());
        }
        if (way.getBound().getMaxLat() > bound.getMaxLat()) {
            bound.setMaxLat(way.getBound().getMaxLat());
        }
    }

    @Override
    public KDItem restructureItem(Bound bound) {

        Relation restructuredRelation = new Relation(id);
        restructuredRelation.setName(name);
        List<Way> restructuredInner = new ArrayList<>();
        List<Way> restructuredOuter = new ArrayList<>();


        for (Way way : inner) {
            if (DistanceUtil.isInsideBox(way.getBound(), bound)) {
                restructuredInner.add(way);
                restructuredRelation.updateBound(way);
            } else {
                Way restructuredWay = (Way) way.restructureItem(bound);
                restructuredInner.add(restructuredWay);
                restructuredRelation.updateBound(restructuredWay);
            }
        }

        for (Way way : outer) {
            if (DistanceUtil.isInsideBox(way.getBound(), bound)) {
                restructuredOuter.add(way);
                restructuredRelation.updateBound(way);
            } else {
                Way restructuredWay = (Way) way.restructureItem(bound);
                restructuredOuter.add(restructuredWay);
                restructuredRelation.updateBound(restructuredWay);
            }
        }

        return restructuredRelation;

    }

    @Override
    public String getType() {
        return "RELATION";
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

        gc.setFillRule(FillRule.EVEN_ODD);
        gc.beginPath();  // Start a single path for all shapes

// First draw all outer paths
        if (type != ElementTypes.COASTLINE) {
            for (Way way : outer) {
                // Compute the first node's coordinates with uniform scaling and offsets.
                float xOnMap = ((bound.getMaxLon() - way.nodes[0].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                float yOnMap = (way.nodes[0].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;

                gc.moveTo(xOnMap, yOnMap);
                for (int i = 1; i < way.nodes.length; i++) {
                    xOnMap = ((bound.getMaxLon() - way.nodes[i].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                    yOnMap = (way.nodes[i].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;
                    gc.lineTo(xOnMap, yOnMap);
                }
                gc.closePath();
            }

// Then draw all inner paths (without beginPath)
            for (Way way : inner) {
                // Compute the first node's coordinates with uniform scaling and offsets.
                float xOnMap = ((bound.getMaxLon() - way.nodes[0].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                float yOnMap = (way.nodes[0].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;

                gc.moveTo(xOnMap, yOnMap);
                for (int i = 1; i < way.nodes.length; i++) {
                    xOnMap = ((bound.getMaxLon() - way.nodes[i].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                    yOnMap = (way.nodes[i].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;
                    gc.lineTo(xOnMap, yOnMap);
                }
                gc.closePath();
            }
        } else { //coastline outer draw
            for (Way way : outer) {
                // Compute the first node's coordinates with uniform scaling and offsets.
                float xOnMap = ((bound.getMaxLon() - way.nodes[0].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                float yOnMap = (way.nodes[0].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;

                gc.lineTo(xOnMap, yOnMap); // HER ER FEJLEN
                for (int i = 1; i < way.nodes.length; i++) {
                    xOnMap = ((bound.getMaxLon() - way.nodes[i].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                    yOnMap = (way.nodes[i].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;
                    gc.lineTo(xOnMap, yOnMap);
                }

            }
            gc.closePath();
        }

// Fill everything at once
        gc.setFill(color);
        gc.fill();

    }

}
