package com.mapofdenmark.Model.Djikstra.GraphADT;

import com.mapofdenmark.Model.ADT.StringDictionary;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;

import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

/**
 * A directed road segment connecting two graph vertices, represented as a sequence of geographic nodes.
 * <p>
 * Each Road has a computed length and traversal weight (based on length and speed limit),
 * along with tagging information describing permitted travel modes and directionality.
 * </p>
 * <p>
 * Road segments are comparable by weight for use in shortest-path algorithms.
 * </p>
 */
public class Road extends Way implements Comparable<Road>, Serializable {
    @Serial
    private static final long serialVersionUID = -1055420249596322166L;

    private int from, to;
    private RoadTagInfo roadTagInfo;
    private double length;
    private double weight;

    /**
     * Constructs a Road with a unique identifier, tagging info, and a list of geographic nodes.
     * <p>
     * Computes the segment length via {@link DistanceUtil#distance(List)},
     * and sets traversal weight = length / maxSpeed.
     * Also updates the bounding box coordinates from the node sequence.
     * </p>
     *
     * @param id the unique OSM-style identifier for this way
     * @param roadTagInfo metadata including speed limit and allowed travel modes
     * @param nodes ordered list of geographic nodes defining the road geometry
     * @param name encoded name byte array (may be null or empty)
     */
    public Road(long id, RoadTagInfo roadTagInfo, List<Node> nodes, byte[] name, Bound bound) {
        super(id);
        from = -1;
        to = -1;
        this.name = name;
        this.nodes = nodes;
        this.roadTagInfo = roadTagInfo;
        length = DistanceUtil.distance(nodes);
        weight = length / getMaxSpeed();
        this.bound = bound;
    }

    public Road(float[] coords) {
        super(1L);
        this.coords = coords;
    }

    public Road (int from, int to, double weight, RoadTagInfo rtg, String name, Bound bound, Node point) {
        super(1L);
        this.from = from;
        this.to = to;
        this.weight = weight;
        this.roadTagInfo = rtg;
        this.name = StringDictionary.getByteChar(name);
        this.bound = bound;
        this.nodes = List.of(point);
        this.coords = new float[]{point.x, point.y};
    }

    /**
     * Returns the source vertex index of this directed road.
     *
     * @return index of the 'from' vertex, or -1 if not set
     */
    public int from() {
        return from;
    }

    /**
     * Returns the destination vertex index of this directed road.
     *
     * @return index of the 'to' vertex, or -1 if not set
     */
    public int to() {
        return to;
    }

    /**
     * Returns the traversal cost weight for this road segment.
     * Typically computed as {@code length / maxSpeed}.
     *
     * @return the weight used in pathfinding comparisons
     */
    public double weight() {
        return weight;
    }

    /**
     * Checks if travel is allowed in the forward direction.
     *
     * @return true if forward travel permitted
     */
    public boolean isForward() {
        return roadTagInfo.isForward();
    }

    /**
     * Checks if travel is allowed in the backward direction.
     *
     * @return true if backward travel permitted
     */
    public boolean isBackward() {
        return roadTagInfo.isBackward();
    }

    /**
     * Checks if cars are permitted on this road.
     *
     * @return true if car travel allowed
     */
    public boolean isCar() {
        return roadTagInfo.isCar();
    }

    /**
     * Checks if bicycles are permitted on this road.
     *
     * @return true if bike travel allowed
     */
    public boolean isBike() {
        return roadTagInfo.isBike();
    }

    /**
     * Checks if walking is permitted on this road.
     *
     * @return true if pedestrian travel allowed
     */
    public boolean isWalk() {
        return roadTagInfo.isWalk();
    }

    /**
     * Retrieves the geometric length of the road segment in meters.
     *
     * @return length in meters
     */
    public double getLength() {
        return length;
    }

    /**
     * Retrieves the maximum speed (in the same units as used by weight calculation).
     *
     * @return maximum allowed speed
     */
    public int getMaxSpeed() {
        return roadTagInfo.getMaxSpeed();
    }

    public void setFrom(int from) {
        this.from = from;
    }

    public void setTo(int to) {
        this.to = to;
    }

    /**
     * Compares this road to another by their weight for ordering in priority queues.
     *
     * @param o the other Road to compare against
     * @return negative if this.weight < o.weight, zero if equal, positive otherwise
     */
    @Override
    public int compareTo(Road o) {
        return Double.compare(weight(), o.weight());
    }

    @Override
    public String toString() {
        return "Road{" +
                "weight=" + weight +
                ", v=" + from +
                ", w=" + to +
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

    /**
     * Returns a string representation, delegating to Way's toString.
     *
     * @return string form of this road
     */


    public boolean isPrivateRoad() {
        return roadTagInfo.isPrivateRoad();
    }


}
