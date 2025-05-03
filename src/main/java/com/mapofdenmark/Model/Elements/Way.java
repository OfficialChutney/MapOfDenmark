package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.ADT.StringDictionary;
import javafx.scene.canvas.GraphicsContext;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;

import java.util.Arrays;
import java.util.List;

/**
 * Represents an OSM way: an ordered sequence of geographic nodes with an identifier,
 * optional name, and rendering capabilities. Implements {@link KDItem} for use in KD-trees.
 */
public class Way implements KDItem, Serializable {
    @Serial
    private static final long serialVersionUID = -3398048291995388679L;

    protected List<Node> nodes;
    protected float[] coords;
    protected long id;
    protected byte[] name;
    protected Bound bound;
    protected boolean isHighway;

    /**
     * Constructs a way with the specified unique identifier.
     * Initializes its bounding box and marks it as non-highway by default.
     *
     * @param id the unique identifier of this way
     */
    public Way(long id) {
        this.id = id;
        nodes = null;
        name = null;
        coords = null;
        isHighway = false;
        this.bound = new Bound();
    }



    public byte[] getNameBytes() {
        return name;
    }

    public void setName(String name) {
        this.name = StringDictionary.getByteChar(name);
    }

    /**
     * Associates an ordered list of nodes with this way and updates its bounds accordingly.
     * If the provided list is empty, this way remains unchanged.
     *
     * @param nodeList the list of {@link Node} objects defining this way's geometry
     */
    public void addNodes(List<Node> nodeList) {
        if (nodeList.isEmpty()) {
            return;
        }

        nodes = nodeList;

    }

    @Override
    public long getID() {
        return id;
    }

    public String getName() {
        return StringDictionary.capitalize(StringDictionary.getString(name));
    }

    @Override
    public List<Node> getNodes() {
        return nodes;
    }

    @Override
    public Point2D.Float getFirstNode() {
        if (nodes != null) {
            return nodes.getFirst();
        } else if (coords != null) {
            return new Point2D.Float(coords[0], coords[1]);
        }
        return null;
    }

    @Override
    public Point2D.Float getLastNode() {
        if (nodes != null) {
            return nodes.getLast();
        } else if (coords != null) {
            return new Point2D.Float(coords[coords.length - 2], coords[coords.length - 1]);
        }
        return null;
    }

    @Override
    public int numOfNodes() {
        if (nodes != null) {
            return nodes.size();
        } else if (coords != null) {
            return coords.length / 2;
        } else {
            throw new RuntimeException("This way is null: " + id);
        }
    }

    /**
     * Expands the bounding box to include the specified node's coordinates.
     *
     * @param node the {@link Point2D.Float} node whose position to include
     */
    public void updateBound(Point2D.Float node) {
        bound.setLon(node.x);
        bound.setLat(node.y);
    }

    /**
     * Recomputes the bounding box to cover all associated nodes.
     * Iterates through the node list and updates min/max bounds.
     */
    public void updateBound() {
        for (Point2D.Float node : nodes) {
            bound.setLon(node.x);
            bound.setLat(node.y);
        }
    }

    @Override
    public Bound getBound() {
        return bound;
    }

    @Override
    public String getType() {
        return "WAY";
    }


    public void draw(GraphicsContext gc, Bound bound, ElementTypes elementType) {
        draw(gc, bound, elementType, 1);
    }

    /**
     * Renders this way on the given JavaFX graphics context.
     * Draws either a stroked line or filled polygon, depending on whether
     * the way is closed or designated path types.
     *
     * @param gc           the {@link GraphicsContext} on which to draw
     * @param bound        the map's {@link Bound} for coordinate transformation
     * @param elementType  the element type determining stroke/fill color
     * @param skipInterval interval for node sampling to reduce draw calls; minimum 1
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

        gc.beginPath();

        // Always draw the first node
        float xOnMap = (float) ((bound.getMaxLon() - coords[0]) * scale + offsetX);
        float yOnMap = (float) ((coords[1] - bound.getMinLat()) * scale + offsetY);

        if (!pointsEqual(getFirstNode(), getLastNode()) || elementType == ElementTypes.HIGHWAY_PATH || elementType == ElementTypes.HIGHWAY_TRACK || elementType == ElementTypes.HIGHWAY_PRIMARY) {
            gc.moveTo(xOnMap, yOnMap);

            for (int i = 1; i < numOfNodes(); i++) {
                int waySkipInterval = skipInterval == 1 ? 1 : (int) (skipInterval * 1.5);
                if (i == numOfNodes() - 1 || i % (waySkipInterval) == 0) {
                    xOnMap = (float) ((bound.getMaxLon() - coords[i * 2]) * scale + offsetX);
                    yOnMap = (float) ((coords[i * 2 + 1] - bound.getMinLat()) * scale + offsetY);
                    gc.lineTo(xOnMap, yOnMap);
                }
            }
            gc.stroke();
        } else {
            gc.moveTo(xOnMap, yOnMap);

            // Draw the rest of the nodes with skipping for filled shapes
            for (int i = 1; i < numOfNodes(); i++) {
                // Skip nodes according to skipInterval, but always include the last node
                if (i == numOfNodes() - 1 || i % skipInterval == 0) {
                    xOnMap = (float) ((bound.getMaxLon() - coords[i * 2]) * scale + offsetX);
                    yOnMap = (float) ((coords[i * 2 + 1] - bound.getMinLat()) * scale + offsetY);
                    gc.lineTo(xOnMap, yOnMap);
                }
            }
            gc.closePath();
            gc.fill();
        }
    }

    /**
     * Serializes node geometry into a flat coordinate array and optionally
     * retains highway details. After conversion, clears the node list to free memory.
     *
     * @param purgeHighways if true, also purges highway node lists; otherwise, retains highways
     */
    @Override
    public void purgeToCoords(boolean purgeHighways) {

        if (nodes == null || (!purgeHighways && isHighway)) return;
        coords = new float[nodes.size() * 2];

        for (int i = 0; i < nodes.size(); i++) {
            coords[i * 2] = nodes.get(i).x;
            coords[i * 2 + 1] = nodes.get(i).y;
        }
        nodes.clear();
        nodes = null;
    }

    @Override
    public float[] coords() {
        return coords;
    }

    /**
     * Utility to compare two geographic points with a small tolerance.
     *
     * @param a first point
     * @param b second point
     * @return {@code true} if both X and Y differ by less than 1e-5
     */
    public static boolean pointsEqual(Point2D.Float a, Point2D.Float b) {
        float epsilon = 1e-5f;

        return Math.abs(a.x - b.x) < epsilon && Math.abs(a.y - b.y) < epsilon;
    }

    public void setHighway(boolean highway) {
        isHighway = highway;
    }

    @Override
    public String toString() {
        return "Way{" +
                "nodes=" + nodes +
                ", coords=" + Arrays.toString(coords) +
                ", id=" + id +
                ", name=" + Arrays.toString(name) +
                ", bound=" + bound +
                ", isHighway=" + isHighway +
                '}';
    }

    public List<Node> getNodeListExplicit() {
        return nodes;
    }
}
