package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.ParserUtil;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.FillRule;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * An OpenStreetMap relation composed of member ways grouped as inner, outer, or other.
 * <p>
 * Supports spatial lookup via KD-tree and can render its geometry on a JavaFX canvas.
 * </p>
 */
public class Relation extends Way implements KDItem, Serializable {
    @Serial
    private static final long serialVersionUID = -4424098763049416488L;

    private List<Way> inner;
    private List<Way> outer;
    private List<Way> other;

    /**
     * Create a new relation with the specified identifier.
     *
     * @param id unique ID for this relation
     */
    public Relation(long id) {
        super(id);
        inner = new ArrayList<>();
        outer = new ArrayList<>();
        other = new ArrayList<>();
    }

    /**
     * Add a way or nested relation under a named role.
     * <p>
     * "outer" members go to the outer list, "inner" to the inner list
     * (unless they loop back, in which case they're treated as outer).
     * Other roles land in the "other" list.
     * </p>
     *
     * @param way  the way (or relation) to add
     * @param role the role string, e.g. "inner" or "outer"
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
     * Merge all members from another relation into this one.
     *
     * @param relation the nested relation whose members to copy
     */
    public void addMember(Relation relation) {
        inner.addAll(relation.getInner());
        outer.addAll(relation.getOuter());
        other.addAll(relation.getOther());
    }


    /**
     * @return member ways that aren't inner or outer
     */
    public List<Way> getOther() {
        return other;
    }


    /**
     * Collect all nodes from inner and outer ways in sequence.
     *
     * @return list of nodes belonging to this relation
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
     * Count every node from both inner and outer member ways.
     *
     * @return total number of nodes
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
     * Find the first node, checking superclass, then outer, inner, and other.
     *
     * @return first Point2D.Float in the geometry, or null if empty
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
     * Find the last node, checking superclass, then outer, inner, and other.
     *
     * @return last Point2D.Float in the geometry, or null if empty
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
     * Include a way's bounds in this relation's bounding box.
     *
     * @param way way whose bounds should be merged
     */
    public void updateBound(Way way) {
        bound.setLon(way.getBound().getMinLon());
        bound.setLon(way.getBound().getMaxLon());
        bound.setLat(way.getBound().getMaxLat());
        bound.setLat(way.getBound().getMinLat());
    }


    /**
     * @return "RELATION" as the KDItem type label
     */
    @Override
    public String getType() {
        return "RELATION";
    }

    /**
     * Draws the relation area on JavaFX canvas, filling between boundaries.
     *
     * @param gc          graphics context to draw on
     * @param bound       map bounds for coordinate conversion
     * @param elementType element type determining fill color
     */
    public void draw(GraphicsContext gc, Bound bound, ElementTypes elementType){
        draw(gc,bound,elementType,1);
    }

    /**
     * Draws the relation, optionally skipping nodes to speed rendering.
     * <p>
     * Uses EVEN_ODD fill rule: outer rings cut holes for inner rings.
     * </p>
     *
     * @param gc            graphics context
     * @param bound         map bounds for scaling
     * @param elementType   determines fill color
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
        gc.fill();
    }

    /**
     * Repair and close inner and outer ways into proper loops.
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
     * @return list of inner boundary ways
     */
    public List<Way> getInner() {
        return inner;
    }


    /**
     * @return list of outer boundary ways
     */
    public List<Way> getOuter() {
        return outer;
    }

    /**
     * Flatten nodes to coords and optionally purge highway details.
     *
     * @param purgeHighways if true, remove detailed nodes from members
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
