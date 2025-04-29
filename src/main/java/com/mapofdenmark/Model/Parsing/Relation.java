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

/**
 * Represents an OSM relation composed of inner, outer, and other member ways,
 * supporting spatial queries and rendering. Extends {@link Way} and implements
 * {@link KDItem} for integration with KD-trees.
 */
public class Relation extends Way implements KDItem, Serializable {
    @Serial
    private static final long serialVersionUID = -4424098763049416488L;

    private List<Way> inner;
    private List<Way> outer;
    private List<Way> other;

    /**
     * Constructs a relation with the given unique identifier.
     *
     * @param id the relation's unique identifier
     */
    public Relation(long id) {
        super(id);
        inner = new ArrayList<>();
        outer = new ArrayList<>();
        other = new ArrayList<>();
    }

    /**
     * Adds a member way or nested relation to this relation under the specified role.
     *
     * @param way  the way to add
     * @param role the role of the way in the relation (e.g., "inner", "outer")
     */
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

    /**
     * Flattens and adds all members from another relation into this one.
     *
     * @param relation the nested relation whose members to include
     */
    public void addMember(Relation relation) {
        inner.addAll(relation.getInner());
        outer.addAll(relation.getOuter());
        other.addAll(relation.getOther());
    }

    /**
     * Returns the list of member ways with non-standard roles.
     *
     * @return list of other member ways
     */
    public List<Way> getOther() {
        return other;
    }

    /**
     * Aggregates and returns all nodes from inner and outer member ways.
     *
     * @return combined list of nodes from this relation
     */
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

    /**
     * Calculates the total number of nodes across inner and outer members.
     *
     * @return total node count
     */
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

    /**
     * Retrieves the first node of this relation, preferring Way superclass
     * then outer, inner, or other members in that order.
     *
     * @return the first node, or null if no nodes exist
     */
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

    /**
     * Retrieves the last node of this relation, preferring Way superclass
     * then outer, inner, or other members in that order.
     *
     * @return the last node, or null if no nodes exist
     */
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

    /**
     * Expands this relation's bounding box to include the bounds of a member way.
     *
     * @param way the member way whose bounds to incorporate
     */
    public void updateBound(Way way) {
        bound.setLon(way.getBound().getMinLon());
        bound.setLon(way.getBound().getMaxLon());
        bound.setLat(way.getBound().getMaxLat());
        bound.setLat(way.getBound().getMinLat());
    }

    /**
     * Returns the type string for KDItem integration.
     *
     * @return "RELATION"
     */
    @Override
    public String getType() {
        return "RELATION";
    }

    /**
     * Renders this relation on a JavaFX canvas, filling with the specified color.
     *
     * @param gc           graphics context to draw on
     * @param bound        map bounding box for coordinate scaling
     * @param elementType  element type defining fill color
     */
    public void draw(GraphicsContext gc, Bound bound, ElementTypes elementType){
        draw(gc,bound,elementType,1);
    }

    /**
     * Renders this relation with optional node skipping to improve performance.
     *
     * @param gc            graphics context to draw on
     * @param bound         map bounding box for coordinate scaling
     * @param elementType   element type defining fill color
     * @param skipInterval  draw every nth node (minimum 1)
     */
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

    /**
     * Repairs and sorts inner and outer member boundaries into closed loops.
     */
    public void sort() {
        if (!inner.isEmpty()) {
            inner = ParserUtil.fixBoundaries(inner, this);
        }
        if (!outer.isEmpty()) {
            outer = ParserUtil.fixBoundaries(outer, this);
        }
    }

    /**
     * Returns the list of inner boundary ways.
     *
     * @return list of inner ways
     */
    public List<Way> getInner() {
        return inner;
    }

    /**
     * Returns the list of outer boundary ways.
     *
     * @return list of outer ways
     */
    public List<Way> getOuter() {
        return outer;
    }

    /**
     * Converts detailed nodes into a flat coordinate array and
     * recursively purges highway details in member ways.
     *
     * @param purgeHighways whether to remove highway detail in sub-ways
     */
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
