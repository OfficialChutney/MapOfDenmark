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
    private List<Way> inner;
    private List<Way> outer;
    private List<Way> other;

    public Relation(long id) {
        super(id);
        inner = new ArrayList<>();
        outer = new ArrayList<>();
        other = new ArrayList<>();
    }

    public void addMember(Way way, String role) {
        if (role.equals("outer")) {
            outer.add(way);
        } else if (role.equals("inner")) {
            inner.add(way);
        } else {
            other.add(way);
        }
    }

    public void addMember(Relation relation) {
        inner.addAll(relation.getInner());
        outer.addAll(relation.getOuter());
        other.addAll(relation.getOther());
    }

    public List<Way> getOther() {
        return other;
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
        return numOfNodes(false);
    }


    public int numOfNodes(boolean ignoreInner) {
        int numOfNodes = 0;
        if (!ignoreInner) {
            if (inner != null) {
                for (Way way : inner) {
                    numOfNodes += way.numOfNodes();
                }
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
        } else if (!other.isEmpty()) {
            return other.getFirst().getFirstNode();
        }
        System.out.println("I am empty");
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
        }else if (!other.isEmpty()) {
            return other.getLast().getLastNode();
        }
        return null;
    }

    public void updateBound(Way way) {
        bound.setLon(way.getBound().getMinLon());
        bound.setLon(way.getBound().getMaxLon());
        bound.setLat(way.getBound().getMaxLat());
        bound.setLat(way.getBound().getMinLat());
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

    public void draw(GraphicsContext gc, Bound bound, Color color) {


        double canvasWidth = gc.getCanvas().getWidth();
        double canvasHeight = gc.getCanvas().getHeight();

        double scale = 640;

        double offsetX = (canvasWidth - (bound.getMaxLon() - bound.getMinLon()) * scale) / 2;
        double offsetY = (canvasHeight - (bound.getMaxLat() - bound.getMinLat()) * scale) / 2;

        gc.setFillRule(FillRule.EVEN_ODD);
        gc.beginPath();  // Start a single path for all shapes

        for (Way way : outer) {

            if(way.getNodes() == null) {
                continue;
            }

            if(way.getNodes().length == 0) {
                continue;
            }

            // Compute the first node's coordinates with uniform scaling and offsets.
            float xOnMap = ((bound.getMaxLon() - way.getNodes()[0].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
            float yOnMap = (way.getNodes()[0].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;

            gc.moveTo(xOnMap, yOnMap);
            for (int i = 1; i < way.getNodes().length; i++) {
                xOnMap = ((bound.getMaxLon() - way.getNodes()[i].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                yOnMap = (way.getNodes()[i].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;
                gc.lineTo(xOnMap, yOnMap);
            }
            gc.closePath();
        }

// Then draw all inner paths (without beginPath)
        for (Way way : inner) {

            if(way.getNodes() == null) {
                continue;
            }

            if (way.getNodes().length == 0) {
                continue;
            }
                // Compute the first node's coordinates with uniform scaling and offsets.
                float xOnMap = ((bound.getMaxLon() - way.getNodes()[0].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                float yOnMap = (way.getNodes()[0].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;

                gc.moveTo(xOnMap, yOnMap);
                for (int i = 1; i < way.getNodes().length; i++) {
                    xOnMap = ((bound.getMaxLon() - way.getNodes()[i].x)) / (bound.getMaxLon() - bound.getMinLon()) * (float) scale + (float) offsetX;
                    yOnMap = (way.getNodes()[i].y - bound.getMinLat()) / (bound.getMaxLat() - bound.getMinLat()) * (float) scale + (float) offsetY;
                    gc.lineTo(xOnMap, yOnMap);
                }
                gc.closePath();

        }

        for (Way way : other) {
            way.draw(gc, bound, color);
        }


// Fill everything at once
        gc.setFill(color);



        gc.fill();

    }

    public void sort() {
        if(!inner.isEmpty()) {
            inner = ParserUtil.fixBoundaries(inner, this);
        }
        if(!outer.isEmpty()) {
            outer = ParserUtil.fixBoundaries(outer, this);
        }
    }


    public List<Way> getInner() {
        return inner;
    }

    public List<Way> getOuter() {
        return outer;
    }

}
