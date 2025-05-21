package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Restriction;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A directed road segment between two graph vertices, defined by a series of geographic nodes.
 * <p>
 * Calculates its total length and derives a traversal weight (length divided by speed limit).
 * Tracks which travel modes (car, bike, walk) and directions (forward/backward) are allowed.
 * </p>
 */
public class Road extends Way implements Comparable<Road>, Serializable {
    @Serial
    private static final long serialVersionUID = -1055420249596322166L;

    private int v, w;
    private RoadTagInfo roadTagInfo;
    private double length;
    private double weight;

    /**
     * Construct a new Road with its identifier, tags, geometry, and name.
     * <p>
     * Computes the length via {@link DistanceUtil#distance(List)}
     * and sets the weight as length divided by {@link #getMaxSpeed()}.
     * Also applies the provided bounding box.
     * </p>
     *
     * @param id          unique OSM-style identifier
     * @param roadTagInfo metadata including speed and allowed modes
     * @param nodes       ordered nodes defining the road path
     * @param name        byte-encoded name (null if unnamed)
     * @param bound       bounding box for this segment
     */
    public Road(long id, RoadTagInfo roadTagInfo, List<Node> nodes, byte[] name, Bound bound) {
        super(id);
        v = -1;
        w = -1;
        this.name = name;
        this.nodes = nodes;
        this.roadTagInfo = roadTagInfo;
        length = DistanceUtil.distance(nodes);
        weight = length / getMaxSpeed();
        this.bound = bound;
        this.roadTagInfo = roadTagInfo;
    }

    public Road (long id, float[] coords) {
        super(id);
        this.coords = coords;
    }

    /**
     * Get the source vertex index for this road.
     *
     * @return starting vertex (or -1 if not set)
     */
    public int from() {
        return v;
    }

    /**
     * Get the destination vertex index for this road.
     *
     * @return ending vertex (or -1 if not set)
     */
    public int to() {
        return w;
    }

    /**
     * The traversal cost weight, used in shortest-path calculations.
     * <p>Computed as {@code length / maxSpeed}.</p>
     *
     * @return cost weight of this segment
     */
    public double weight() {
        return weight;
    }

    /**
     * Can vehicles travel in the forward direction along this road?
     *
     * @return true if forward travel is allowed
     */
    public boolean isForward() {
        return roadTagInfo.isForward();
    }

    /**
     * Can vehicles travel in the backward direction along this road?
     *
     * @return true if backward travel is allowed
     */
    public boolean isBackward() {
        return roadTagInfo.isBackward();
    }

    /**
     * Are cars permitted on this road segment?
     *
     * @return true if car travel is allowed
     */
    public boolean isCar() {
        return roadTagInfo.isCar();
    }

    /**
     * Are bicycles permitted on this road segment?
     *
     * @return true if bike travel is allowed
     */
    public boolean isBike() {
        return roadTagInfo.isBike();
    }

    /**
     * Are pedestrians permitted on this road segment?
     *
     * @return true if walking is allowed
     */
    public boolean isWalk() {
        return roadTagInfo.isWalk();
    }

    /**
     * Get the geometric length of this road in meters.
     *
     * @return total length from the node list
     */
    public double getLength() {
        return length;
    }

    /**
     * Get the speed limit used to calculate the traversal weight.
     *
     * @return maximum allowed speed on this segment
     */
    public int getMaxSpeed() {
        return roadTagInfo.getMaxSpeed();
    }

    public void setFrom(int from) {
        v = from;
    }

    public void setTo(int to) {
        w = to;
    }

    /**
     * Compare roads by their traversal weight for ordering.
     *
     * @param o another Road to compare against
     * @return negative if this road is "lighter", positive if heavier
     */
    @Override
    public int compareTo(Road o) {
        return Double.compare(weight(), o.weight());
    }

    /**
     * Generate a concise summary of this road for debugging.
     *
     * @return text representation of road properties
     */
    @Override
    public String toString() {
        return "Road{" +
                "weight=" + weight +
                ", v=" + v +
                ", w=" + w +
                ", roadTagInfo=" + roadTagInfo +
                ", length=" + length +
                ", isHighway=" + isHighway +
                ", bound=" + bound +
                ", name=" + Arrays.toString(name) +
                ", id=" + id +
                ", coords=" + Arrays.toString(coords) +
                ", nodes=" + nodes +
                '}';
    }
    public boolean isPrivateRoad() {
        return roadTagInfo.isPrivateRoad();
    }
}
