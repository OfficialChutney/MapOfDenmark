package com.mapofdenmark.Model.Dijkstra.GraphADT;

import java.io.Serial;
import java.io.Serializable;

/**
 * Holds tags about who can use a road segment, which way it's allowed to go,
 * and its speed limit.
 */
public class RoadTagInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = -3208082617017808789L;

    private boolean car, bike, walk, forward, backward, privateRoad;
    private int maxSpeed;

    /**
     * Create tag info for a road.
     *
     * @param car         allow motor vehicles?
     * @param bike        allow bicycles?
     * @param walk        allow pedestrians?
     * @param forward     allow travel in the forward direction?
     * @param backward    allow travel in the reverse direction?
     * @param maxSpeed    top speed permitted on this segment
     * @param privateRoad true if this is a private road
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
     * Can cars use this segment?
     *
     * @return true when motor vehicles are allowed
     */
    public boolean isCar() {
        return car;
    }

    /**
     * Can bikes use this segment?
     *
     * @return true when bicycles are allowed
     */
    public boolean isBike() {
        return bike;
    }

    /**
     * Can pedestrians use this segment?
     *
     * @return true when walking is allowed
     */
    public boolean isWalk() {
        return walk;
    }

    /**
     * Is travel forward along this segment allowed?
     *
     * @return true when forward movement is permitted
     */
    public boolean isForward() {
        return forward;
    }

    /**
     * Is travel backward along this segment allowed?
     *
     * @return true when reverse movement is permitted
     */
    public boolean isBackward() {
        return backward;
    }

    /**
     * What’s the speed limit here?
     *
     * @return maximum allowed speed
     */
    public int getMaxSpeed() {
        return maxSpeed;
    }

    /**
     * Is this road marked as private?
     *
     * @return true for private roads
     */
    public boolean isPrivateRoad() {
        return privateRoad;
    }
}
