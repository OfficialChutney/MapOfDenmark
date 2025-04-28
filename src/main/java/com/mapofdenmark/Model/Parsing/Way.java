package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.*;
import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.lang.annotation.ElementType;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.mapofdenmark.Model.Parsing.ParserUtil.pointsEqual;

public class Way implements KDItem, Serializable {
    @Serial
    private static final long serialVersionUID = -3398048291995388679L;

    protected List<Node> nodes;
    protected float[] coords;
    protected long id;
    protected byte[] name;
    protected Bound bound;
    protected boolean isHighway;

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

    public void updateBound(Point2D.Float node) {
        bound.setLon(node.x);
        bound.setLat(node.y);
    }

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

        if (!pointsEqual(getFirstNode(), getLastNode()) || elementType == ElementTypes.HIGHWAY_PATH || elementType == ElementTypes.HIGHWAY_TRACK) {
            gc.setStroke(elementType.color);
            gc.moveTo(xOnMap, yOnMap);

            // Draw the rest of the nodes with skipping
            for (int i = 1; i < numOfNodes(); i++) {
                // Skip nodes according to skipInterval, but always include the last node
                int waySkipInterval = skipInterval == 1 ? 1 : skipInterval * 2;
                if (i == numOfNodes() - 1 || i % (waySkipInterval) == 0) {
                    xOnMap = (float) ((bound.getMaxLon() - coords[i * 2]) * scale + offsetX);
                    yOnMap = (float) ((coords[i * 2 + 1] - bound.getMinLat()) * scale + offsetY);
                    gc.lineTo(xOnMap, yOnMap);
                }
            }
            gc.stroke();
        } else {
            gc.setFill(elementType.color);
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

    public static boolean pointsEqual(Point2D.Float a, Point2D.Float b) {
        float epsilon = 1e-5f;

        return Math.abs(a.x - b.x) < epsilon && Math.abs(a.y - b.y) < epsilon;
    }

    public void setHighway(boolean highway) {
        isHighway = highway;
    }
}
