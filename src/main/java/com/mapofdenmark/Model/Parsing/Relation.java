package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class Relation extends Way implements KDItem, Serializable {
    @Serial
    private static final long serialVersionUID = -4424098763049416488L;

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

        if (way instanceof Relation r) {
            addMember(r);
        } else {
            if (role.equals("outer")) {
                outer.add(way);
            } else if (role.equals("inner")) {
                if (way.getFirstNode() == way.getLastNode()) {
                    inner.add(way);
                } else {
                    outer.add(way);
                }

            } else {
                other.add(way);
            }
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
    public List<Node> getNodes() {
        List<Node> nodes = new ArrayList<>(numOfNodes());
        for (Way way : inner) {
            List<Node> innerNodes = way.getNodes();
            nodes.addAll(innerNodes);
        }

        for (Way way : outer) {
            List<Node> outerNodes = way.getNodes();
            nodes.addAll(outerNodes);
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
        } else if (!other.isEmpty()) {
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
    public String getType() {
        return "RELATION";
    }

    public void draw(GraphicsContext gc, Bound bound, ElementTypes elementType){
        draw(gc,bound,elementType,1);
    }

    public void draw(GraphicsContext gc, Bound bound, ElementTypes elementType, int skipInterval) {
        if (skipInterval < 1) {
            skipInterval = 1;
        }
        double canvasWidth = gc.getCanvas().getWidth();
        double canvasHeight = gc.getCanvas().getHeight();

        double scaleX = canvasWidth / (bound.getMaxLon() - bound.getMinLon());
        double scaleY = canvasHeight / (bound.getMaxLat() - bound.getMinLat());

        double scale = Math.min(scaleX, scaleY);

        double offsetX = (canvasWidth - (bound.getMaxLon() - bound.getMinLon()) * scale) / 2;
        double offsetY = (canvasHeight - (bound.getMaxLat() - bound.getMinLat()) * scale) / 2;

        gc.setFillRule(FillRule.EVEN_ODD);
        gc.beginPath();  // Start a single path for all shapes

        // Draw outer ways with node skipping
        for (Way way : outer) {
            if (way.numOfNodes() == 0) continue;

            // Always draw first node
            float xOnMap = (float) ((bound.getMaxLon() - way.coords[0]) * scale + offsetX);
            float yOnMap = (float) ((way.coords[1] - bound.getMinLat()) * scale + offsetY);
            gc.moveTo(xOnMap, yOnMap);

            // Draw remaining nodes with skipping
            for (int i = 1; i < way.numOfNodes(); i++) {
                // Include node if it's the last one or matches skip interval
                if (i == way.numOfNodes() - 1 || i % skipInterval == 0) {
                    xOnMap = (float) ((bound.getMaxLon() - way.coords()[i * 2]) * scale + offsetX);
                    yOnMap = (float) ((way.coords()[i * 2 + 1] - bound.getMinLat()) * scale + offsetY);
                    gc.lineTo(xOnMap, yOnMap);
                }
            }
            gc.closePath();
        }

        // Draw inner ways with node skipping
        for (Way way : inner) {
            if (way.numOfNodes() == 0) continue;

            // Always draw first node
            float xOnMap = (float) ((bound.getMaxLon() - way.coords()[0]) * scale + offsetX);
            float yOnMap = (float) ((way.coords[1] - bound.getMinLat()) * scale + offsetY);
            gc.moveTo(xOnMap, yOnMap);

            // Draw remaining nodes with skipping
            for (int i = 1; i < way.numOfNodes(); i++) {
                // Include node if it's the last one or matches skip interval
                if (i == way.numOfNodes() - 1 || i % skipInterval == 0) {
                    xOnMap = (float) ((bound.getMaxLon() - way.coords()[i * 2]) * scale + offsetX);
                    yOnMap = (float) ((way.coords()[i * 2 + 1] - bound.getMinLat()) * scale + offsetY);
                    gc.lineTo(xOnMap, yOnMap);
                }
            }
            gc.closePath();
        }

        // Draw other ways (delegate to their own draw methods with skipInterval)
        for (Way way : other) {
            way.draw(gc, bound, elementType, skipInterval);
        }

        // Fill everything at once
        gc.setFill(elementType.color);
        gc.fill();
    }

    public void sort() {
        if (!inner.isEmpty()) {
            inner = ParserUtil.fixBoundaries(inner, this);
        }
        if (!outer.isEmpty()) {
            outer = ParserUtil.fixBoundaries(outer, this);
        }
    }


    public List<Way> getInner() {
        return inner;
    }

    public List<Way> getOuter() {
        return outer;
    }

    @Override
    public void purgeToCoords(boolean purgeHighways) {
        if (nodes != null) {
            coords = new float[nodes.size() * 2];
            for (int i = 0; i < nodes.size(); i++) {
                coords[i * 2] = nodes.get(i).x;
                coords[i * 2 + 1] = nodes.get(i).y;
            }
            nodes.clear();
            nodes = null;
        }

        for (Way way : outer) {
            way.purgeToCoords(purgeHighways);
        }

        for (Way way : inner) {
            way.purgeToCoords(purgeHighways);
        }

        for (Way way : other) {
            way.purgeToCoords(purgeHighways);
        }

    }

}
