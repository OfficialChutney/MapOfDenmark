package com.mapofdenmark.Model.Graph.GraphADT;

import java.io.Serial;
import java.io.Serializable;

/**
 * Metadata describing permitted travel modes, directionality, and speed limit for a road segment.
 * <p>
 * Instances encapsulate whether cars, bikes, and pedestrians are allowed,
 * whether the segment is traversable forward and/or backward, and the maximum speed.
 * </p>
 */
public class RoadTagInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = -3208082617017808789L;

    private boolean car, bike, walk, forward, backward, privateRoad;
    private int maxSpeed;

    /**
     * Constructs tag information for a road segment.
     *
     * @param car      true if motor vehicles are permitted
     * @param bike     true if bicycles are permitted
     * @param walk     true if pedestrians are permitted
     * @param forward  true if travel in the forward direction is allowed
     * @param backward true if travel in the backward direction is allowed
     * @param maxSpeed the maximum allowed speed on this segment (in units consistent with weight calculation)
     */
    public RoadTagInfo(boolean car, boolean bike, boolean walk, boolean forward, boolean backward, int maxSpeed, boolean privateRoad) {
        this.car = car;
        this.bike = bike;
        this.walk = walk;
        this.forward = forward;
        this.backward = backward;
        this.maxSpeed = maxSpeed;
        this.privateRoad = privateRoad;
    }

    /**
     * @return true if cars are permitted on this road
     */
    public boolean isCar() {
        return car;
    }

    /**
     * @return true if bicycles are permitted on this road
     */
    public boolean isBike() {
        return bike;
    }

    /**
     * @return true if pedestrians are permitted on this road
     */
    public boolean isWalk() {
        return walk;
    }

    /**
     * @return true if forward travel is permitted
     */
    public boolean isForward() {
        return forward;
    }

    /**
     * @return true if backward travel is permitted
     */
    public boolean isBackward() {
        return backward;
    }

    /**
     * @return the maximum allowed speed on this segment
     */
    public int getMaxSpeed() {
        return maxSpeed;
    }

    public boolean isPrivateRoad() {
        return privateRoad;
    }
}
